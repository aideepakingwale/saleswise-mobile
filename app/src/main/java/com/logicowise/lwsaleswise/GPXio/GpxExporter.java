package com.logicowise.lwsaleswise.GPXio;

import android.location.Location;

import com.logicowise.lwsaleswise.R;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.util.Locale;

public class GpxExporter {

    private static final NumberFormat ELEVATION_FORMAT = NumberFormat.getInstance(Locale.US);
    private static final NumberFormat COORDINATE_FORMAT = NumberFormat.getInstance(Locale.US);

    static {
    /*
     * GPX readers expect to see fractional numbers with US-style punctuation.
     * That is, they want periods for decimal points, rather than commas.
     */
        ELEVATION_FORMAT.setMaximumFractionDigits(1);
        ELEVATION_FORMAT.setGroupingUsed(false);

        COORDINATE_FORMAT.setMaximumFractionDigits(6);
        COORDINATE_FORMAT.setMaximumIntegerDigits(3);
        COORDINATE_FORMAT.setGroupingUsed(false);
    }

    private PrintWriter printWriter;

    public String getExtension() {
        return "GPX";
    }

    public void prepare(OutputStream outputStream) {
        this.printWriter = new PrintWriter(outputStream);
    }

    public void close() {
        if (printWriter != null) {
            printWriter.flush();
            printWriter = null;
        }
    }


    public void writeHeader() {
        if (printWriter != null) {
            printWriter.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            printWriter.println("<gpx");
            printWriter.println("version=\"1.1\"");
            printWriter.println(
                    "creator=\"" + "Logicowise Systems Pvt. Ltd." + "\"" +">");


            /*printWriter.println("<metadata>");
            printWriter.println("<name>" + StringUtils.formatCData("Logicowise") + "</name>");
            printWriter.println("<d>" + StringUtils.formatCData("Logicowise exported data") + "</d>");
            printWriter.println("</metadata>");*/
        }
    }

    public void writeFooter() {
        if (printWriter != null) {
            printWriter.println("</gpx>");
        }
    }

    public void writeBeginWaypoints() {
        // Do nothing
    }


    public void writeEndWaypoints() {
        // Do nothing
    }


    public void writeWaypoint(Location location) {
        if (printWriter != null) {
            if (location != null) {
                printWriter.println("<wpt " + formatLocation(location) + ">");
                if (location.hasAltitude()) {
                    printWriter.println("<e>" + ELEVATION_FORMAT.format(location.getAltitude()) + "</e>");
                }
                printWriter.println(
                        "<t>" + StringUtils.formatDateTimeIso8601(location.getTime()) + "</t>");
                printWriter.println("</wpt>");
            }
        }
    }

    /**
     * Formats a location with latitude and longitude coordinates.
     *
     * @param location the location
     */
    private String formatLocation(Location location) {
        return "lat=\"" + COORDINATE_FORMAT.format(location.getLatitude()) + "\" lon=\""
                + COORDINATE_FORMAT.format(location.getLongitude()) + "\"";
    }


    public void writeBeginTrack(Location startLocation) {
        if (printWriter != null) {
            printWriter.println("<tr>");
            printWriter.println("<n>" + R.string.app_name +"</n>");
//            printWriter.println("<d>" + StringUtils.formatCData(track.getDescription()) + "</d>");
//            printWriter.println("<type>" + StringUtils.formatCData(track.getCategory()) + "</type>");
        }
    }

    public void writeEndTrack(Location endLocation) {
        if (printWriter != null) {
            printWriter.println("</tr>");
        }
    }

    public void writeOpenSegment() {
        printWriter.println("<trs>");
    }

    public void writeCloseSegment() {
        printWriter.println("</trs>");
    }


    public void writeLocation(Location location) {
        if (printWriter != null) {
            printWriter.println("<trpt " + formatLocation(location) + ">");
            if (location.hasAltitude()) {
                printWriter.println("<e>" + ELEVATION_FORMAT.format(location.getAltitude()) + "</e>");
            }
            printWriter.println(
                    "<t>" + StringUtils.formatDateTimeIso8601(location.getTime()) + "</t>");
            printWriter.println("</trpt>");
        }
    }
}