package com.acme.stock.supplier;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;

public class ParserRegistry {

    private static final Map<String, String> PARSERS = Map.of(
            "csv", "com.acme.stock.supplier.CsvPriceListParser",
            "xlsx", "com.acme.stock.supplier.ExcelPriceListParser",
            "tanphu", "com.acme.stock.supplier.vendor.TanPhuPriceListParser");

    public PriceListParser forFormat(String format) {
        String className = PARSERS.get(format);
        if (className == null) {
            throw new IllegalArgumentException("Định dạng không hỗ trợ: " + format);
        }
        try {
            return (PriceListParser) Class.forName(className).getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException
                | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Không khởi tạo được parser " + className, e);
        }
    }
}
