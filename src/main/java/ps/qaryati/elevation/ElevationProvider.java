package ps.qaryati.elevation;

interface ElevationProvider {
    record Reading(double meters, String source) {}
    Reading lookup(Coordinates point);
}
