package ma.inpt.registry.web;

import org.springframework.http.MediaType;

/** Formats de representation proposes (negociation de contenu, Devoir 3). */
public final class Formats {

    public static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    public static final String XML = MediaType.APPLICATION_XML_VALUE;
    public static final String CSV = "text/csv";
    public static final MediaType CSV_TYPE = MediaType.parseMediaType(CSV);

    private Formats() {
    }
}
