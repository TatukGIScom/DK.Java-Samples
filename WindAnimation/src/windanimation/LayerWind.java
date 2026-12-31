/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * Custom layer which draws particles moved by the wind.
 *
 * Particles are drawn on a bitmap kept between frames. Before each frame the
 * bitmap is made a bit more transparent, so older parts of traces disappear.
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_Layer.setUp       - overridden to prepare the layer
 *   TGIS_Layer.DrawEx      - overridden to draw the layer
 *   TGIS_Bitmap            - bitmap with traces of particles
 *   TGIS_RendererAbstract, TGIS_RendererContext
 *                          - drawing on the bitmap and on the map
 */
package windanimation;

import java.io.IOException;
import tatukgis.jdk.IGIS_ViewerParent;
import tatukgis.jdk.TGIS_Bitmap;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerSubType;
import tatukgis.jdk.TGIS_ParamsSectionPixel;
import tatukgis.jdk.TGIS_RendererAbstract;
import tatukgis.jdk.TGIS_RendererContext;
import tatukgis.rtl.TPoint;
import tatukgis.rtl.TRect;

public class LayerWind extends TGIS_Layer {

    private static final int   NUMBER_OF_PARTICLES = 4000;
    private static final int   FADING_EFFECT       = 80;
    private static final float SPEED_FACTOR        = 1.33f;
    private static final float ANIMATION_SPEED     = 1.5f;

    private WindEngine  engine;
    private TGIS_Bitmap buffer;

    public LayerWind() {
        super();
        getParamsList().SetUp(new TGIS_ParamsSectionPixel());

        // FSubType is a set of TGIS_LayerSubType stored as bit flags
        FSubType = FSubType | (1 << TGIS_LayerSubType.Persistent);
        FIsModified = false;
    }

    @Override
    protected void doDestroy() {
        if (buffer != null) {
            buffer.Dispose();
            buffer = null;
        }
        super.doDestroy();
    }

    /**
     * Prepares the layer: coordinate system, extent and wind data.
     */
    @Override
    protected void setUp() {
        super.setUp();

        SetCSByEPSG(4326);
        FExtent = getCS().getValidityExtent();

        engine = new WindEngine(NUMBER_OF_PARTICLES);
        try {
            engine.loadDataFromJSON(getClass().getResourceAsStream("/resources/wind-global.json"));
        }
        catch (IOException ex) {
            throw new IllegalStateException("Wind data cannot be read", ex);
        }
    }

    /**
     * Draws the next frame of the animation.
     */
    @Override
    public boolean DrawEx(TGIS_Extent _extent) {
        IGIS_ViewerParent     parent;
        TGIS_RendererAbstract rdr;
        TRect                 rct;
        TRect                 full;
        int                   w, h;

        if (!IsVisible(_extent)) return false;

        rdr = (TGIS_RendererAbstract) getRenderer();
        parent = getViewer().Ref.getViewerParent();
        w = parent.ControlCanvasWidth();
        h = parent.ControlCanvasHeight();

        prepareBuffer(w, h);

        // place of the map extent on the screen
        rct = getViewer().Ref.MapToScreenRect(_extent);
        engine.update(rct, _extent, ANIMATION_SPEED);

        drawParticles(rdr, parent, w, h);

        // put the bitmap on the map
        full = new TRect();
        full.Right = w;
        full.Bottom = h;
        rdr.CanvasDrawBitmap(buffer, full);
        return true;
    }

    /**
     * Creates the bitmap, also after the size of the viewer was changed, or
     * makes the previous frame more transparent.
     */
    private void prepareBuffer(int _width, int _height) {
        int alpha;

        if (buffer != null && (buffer.getWidth() != _width || buffer.getHeight() != _height)) {
            buffer.Dispose();
            buffer = null;
        }

        if (buffer == null) {
            buffer = new TGIS_Bitmap(_width, _height);
            buffer.MakeTransparent();
            return;
        }

        // the faster the wind, the longer the traces
        alpha = Math.round(FADING_EFFECT + engine.getAverageSpeed() * SPEED_FACTOR);
        buffer.ApplyOpacity(Math.max(8, Math.min(alpha, 100)));
    }

    /**
     * Draws particles on the bitmap.
     */
    private void drawParticles(TGIS_RendererAbstract _rdr, IGIS_ViewerParent _parent, int _width, int _height) {
        TGIS_RendererAbstract rnd;
        TGIS_RendererContext  ctx;

        ctx = new TGIS_RendererContext();
        rnd = _rdr.CreateInstance();
        try {
            ctx.AssignBaseMap(buffer, false);
            rnd.CreateContext(
                _parent, getViewer().Ref, ctx, new TPoint(0, 0), _width, _height, getViewer().Ref.getPPI(), 100
            );
            try {
                rnd.PrepareDraw();
                engine.drawParticles(rnd);
                rnd.AfterDraw();
            }
            finally {
                rnd.ReleaseContext();
            }
        }
        finally {
            rnd.Dispose();
            ctx.Dispose();
        }
    }
}
