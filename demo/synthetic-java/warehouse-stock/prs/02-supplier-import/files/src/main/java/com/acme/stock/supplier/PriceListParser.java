package com.acme.stock.supplier;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface PriceListParser {

    List<PriceLine> parse(InputStream in) throws IOException;
}
