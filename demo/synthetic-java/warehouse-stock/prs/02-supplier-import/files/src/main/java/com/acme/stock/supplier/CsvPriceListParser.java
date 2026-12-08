package com.acme.stock.supplier;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvPriceListParser implements PriceListParser {

    @Override
    public List<PriceLine> parse(InputStream in) throws IOException {
        List<PriceLine> out = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line = r.readLine();
            while ((line = r.readLine()) != null) {
                String[] f = line.split(",");
                if (f.length >= 4) {
                    out.add(new PriceLine(f[0].trim(), f[1].trim(), new BigDecimal(f[2].trim()), Integer.parseInt(f[3].trim())));
                }
            }
        }
        return out;
    }
}
