/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * GPSTracker sample - position read from NMEA 0183 sentences.
 */
package gpstracker;

/**
 * The last known data of a GPS receiver.
 */
class GpsPosition implements Cloneable {

    // error of a position in meters for HDOP 1
    private static final double METERS_PER_HDOP = 5;

    // number of the first and the last fields used in sentences
    private static final int GGA_FIELDS = 10;
    private static final int RMC_FIELDS = 10;

    private boolean valid;
    private double  longitude;
    private double  latitude;
    private double  altitude;
    private double  speed;
    private double  course;
    private double  hdop = 1;
    private int     satellites;
    private String  time = "";
    private String  date = "";

    @Override
    public GpsPosition clone() {
        try {
            return (GpsPosition) super.clone();
        }
        catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);
        }
    }

    /**
     * Checks the sum of characters written after "*".
     */
    private static boolean isCorrect(String _sentence) {
        int sum;
        int pos;

        pos = _sentence.indexOf('*');
        if (!_sentence.startsWith("$") || pos < 0) return false;

        sum = 0;
        for (int i = 1; i < pos; i++)
            sum ^= _sentence.charAt(i);
        return String.format("%02X", sum).equalsIgnoreCase(_sentence.substring(pos + 1).trim());
    }

    /**
     * Reads a sentence.
     *
     * @return true if the sentence has a valid position
     */
    boolean parse(String _sentence) {
        String[] fields;
        String   type;

        if (!isCorrect(_sentence)) return false;

        // two characters before the type tell the system: GP, GL, GN...
        fields = _sentence.substring(0, _sentence.indexOf('*')).split(",", -1);
        type = fields[0].substring(Math.max(1, fields[0].length() - 3));
        try {
            if ("GGA".equals(type) && fields.length >= GGA_FIELDS)
                return parseGGA(fields);
            else if ("RMC".equals(type) && fields.length >= RMC_FIELDS)
                return parseRMC(fields);
        }
        catch (NumberFormatException ex) {
            // damaged sentences are skipped
        }
        return false;
    }

    /**
     * Position, number of satellites, HDOP, altitude.
     */
    private boolean parseGGA(String[] _fields) {
        valid = !"0".equals(_fields[6]) && !_fields[2].isEmpty() && !_fields[4].isEmpty();
        satellites = (int) number(_fields[7]);
        if (!valid) return false;

        time = _fields[1];
        latitude = angle(_fields[2], "S".equals(_fields[3]));
        longitude = angle(_fields[4], "W".equals(_fields[5]));
        hdop = number(_fields[8]);
        altitude = number(_fields[9]);
        return true;
    }

    /**
     * Position, speed, course, date.
     */
    private boolean parseRMC(String[] _fields) {
        valid = "A".equals(_fields[2]) && !_fields[3].isEmpty() && !_fields[5].isEmpty();
        if (!valid) return false;

        time = _fields[1];
        latitude = angle(_fields[3], "S".equals(_fields[4]));
        longitude = angle(_fields[5], "W".equals(_fields[6]));
        speed = number(_fields[7]) * 1.852;
        course = number(_fields[8]);
        date = _fields[9];
        return true;
    }

    private static double number(String _text) {
        return _text.isEmpty() ? 0 : Double.parseDouble(_text);
    }

    /**
     * Converts dddmm.mmmm to radians.
     */
    private static double angle(String _text, boolean _negative) {
        double val;
        double res;

        val = Double.parseDouble(_text);
        res = Math.floor(val / 100);
        res += (val - 100 * res) / 60;
        return Math.toRadians(_negative ? -res : res);
    }

    boolean isValid() {
        return valid;
    }

    /**
     * Longitude in radians, like in all functions of DK for WGS 84.
     */
    double getLongitude() {
        return longitude;
    }

    /**
     * Latitude in radians.
     */
    double getLatitude() {
        return latitude;
    }

    /**
     * Altitude above the mean sea level, in meters.
     */
    double getAltitude() {
        return altitude;
    }

    /**
     * Speed in kilometers per hour.
     */
    double getSpeed() {
        return speed;
    }

    /**
     * Direction of the movement, in degrees from the north.
     */
    double getCourse() {
        return course;
    }

    int getSatellites() {
        return satellites;
    }

    /**
     * Estimated error of the position, in meters.
     */
    double getPrecision() {
        return (hdop > 0 ? hdop : 1) * METERS_PER_HDOP;
    }

    /**
     * Date and time as yyyy-mm-dd hh:mm:ss, UTC.
     */
    String getTime() {
        String res;

        res = "";
        if (date.length() == 6)
            res = "20" + date.substring(4) + "-" + date.substring(2, 4) + "-" + date.substring(0, 2) + " ";
        if (time.length() >= 6)
            res += time.substring(0, 2) + ":" + time.substring(2, 4) + ":" + time.substring(4, 6);
        return res;
    }
}
