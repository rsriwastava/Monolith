package com.quantlab.core.util;

import com.quantlab.core.model.HolidayResponse;
import com.quantlab.core.service.HolidayService;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CompressionUtils {

    @Autowired
    private HolidayService holidayService;

//    public static byte[] compress(byte[] data) throws IOException {
//        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
//        try (GZIPOutputStream gzipOut = new GZIPOutputStream(byteStream)) {
//            gzipOut.write(data);
//        }
//        return byteStream.toByteArray();
//    }
//
//    public static byte[] decompress(byte[] compressed) throws IOException {
//        ByteArrayInputStream byteIn = new ByteArrayInputStream(compressed);
//        try (GZIPInputStream gzipIn = new GZIPInputStream(byteIn)) {
//            ByteArrayOutputStream out = new ByteArrayOutputStream();
//            byte[] buffer = new byte[4096];
//            int len;
//            while ((len = gzipIn.read(buffer)) > 0) {
//                out.write(buffer, 0, len);
//            }
//            return out.toByteArray();
//        }
//    }


    public static LocalDate getPreviousTradingDay(LocalDate currentDate, HolidayService holidayService) {
        LocalDate prevDay = currentDate.minusDays(1);

        while (true) {
            if (prevDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
                prevDay = prevDay.minusDays(2);
                continue;
            } else if (prevDay.getDayOfWeek() == DayOfWeek.SATURDAY) {
                prevDay = prevDay.minusDays(1);
                continue;
            }

            // Skip holidays
            String formattedDay = prevDay.format(DateTimeFormatter.ofPattern("ddMMMyyyy", Locale.ENGLISH));
            HolidayResponse holidayResponse = holidayService.getHolidayResponse(HolidayService.HOLIDAY_REDIS_KEY);

            boolean isHoliday = holidayResponse != null &&
                    holidayResponse.getResult().entrySet().stream()
                            .filter(entry -> entry.getKey().startsWith("NSEFO") || entry.getKey().startsWith("BSEFO"))
                            .flatMap(entry -> entry.getValue().getHoliday().stream())
                            .anyMatch(date -> date.equalsIgnoreCase(formattedDay));

            if (isHoliday) {
                prevDay = prevDay.minusDays(1);
                continue;
            }

            break;
        }

        return prevDay;
    }
}

