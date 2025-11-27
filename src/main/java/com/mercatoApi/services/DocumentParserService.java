package com.mercatoApi.services;

import org.apache.tika.Tika;
import java.io.InputStream;

public class DocumentParserService {

    public String parseDocument(InputStream stream) throws Exception {
        Tika tika = new Tika();
        return tika.parseToString(stream);
    }

}
