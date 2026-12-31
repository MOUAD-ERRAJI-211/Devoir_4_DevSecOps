package ma.inpt.registry.web;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.dto.Views.PageV2;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Representation CSV (text/csv, RFC 4180) des reponses de l'API (Devoir 3, negociation de contenu).
 * <ul>
 *   <li>une liste paginee donne une ligne par element (la pagination est dans X-Total-Count et Link) ;</li>
 *   <li>une ressource seule donne une ligne ;</li>
 *   <li>les objets imbriques sont aplatis (owner.firstName), les tableaux joints par « | » ;</li>
 *   <li>les liens hypermedia (_links) ne sont pas repris : ils n'ont pas de sens dans un tableur ;</li>
 *   <li>l'en-tete des colonnes est traduit quand le client a choisi une langue (cle csv.&lt;colonne&gt;).</li>
 * </ul>
 */
public class CsvHttpMessageConverter extends AbstractHttpMessageConverter<Object> {

    public CsvHttpMessageConverter() {
        super(StandardCharsets.UTF_8, Formats.CSV_TYPE);
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        return true;
    }

    @Override
    public boolean canRead(Class<?> clazz, org.springframework.http.MediaType mediaType) {
        return false;
    }

    @Override
    protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage) {
        throw new HttpMessageNotReadableException("CSV en lecture non pris en charge", inputMessage);
    }

    @Override
    protected void writeInternal(Object body, HttpOutputMessage output) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();
        for (Object item : items(body)) {
            Map<String, String> row = new LinkedHashMap<>();
            flatten("", item, row);
            rows.add(row);
        }
        Set<String> columns = new LinkedHashSet<>();
        rows.forEach(r -> columns.addAll(r.keySet()));
        boolean translate = DateFormats.chosenLocale() != null;

        Writer w = new OutputStreamWriter(output.getBody(), StandardCharsets.UTF_8);
        w.write(columns.stream()
                .map(c -> escape(translate ? Messages.textOr("csv." + c, c) : c))
                .collect(Collectors.joining(",")));
        w.write("\r\n");
        for (Map<String, String> row : rows) {
            w.write(columns.stream().map(c -> escape(row.getOrDefault(c, ""))).collect(Collectors.joining(",")));
            w.write("\r\n");
        }
        w.flush();
    }

    private static Collection<?> items(Object body) {
        if (body instanceof PageResponse<?> p) {
            return p.data();
        }
        if (body instanceof PageV2<?> p) {
            return p.data();
        }
        if (body instanceof Collection<?> c) {
            return c;
        }
        return List.of(body);
    }

    private static void flatten(String prefix, Object value, Map<String, String> row) {
        if (value == null) {
            if (!prefix.isEmpty()) {
                row.put(prefix, "");
            }
            return;
        }
        if (value instanceof Record r) {
            for (RecordComponent c : r.getClass().getRecordComponents()) {
                if (c.getName().equals("links") || c.isAnnotationPresent(JsonIgnore.class)) {
                    continue;
                }
                try {
                    flatten(join(prefix, c.getName()), c.getAccessor().invoke(r), row);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            }
        } else if (value instanceof Map<?, ?> m) {
            m.forEach((k, v) -> {
                if (!"_links".equals(k)) {
                    flatten(join(prefix, String.valueOf(k)), v, row);
                }
            });
        } else if (value instanceof Collection<?> c) {
            row.put(prefix, c.stream().map(String::valueOf).collect(Collectors.joining("|")));
        } else {
            row.put(prefix.isEmpty() ? "tag" : prefix, String.valueOf(value));
        }
    }

    private static String join(String prefix, String name) {
        return prefix.isEmpty() ? name : prefix + "." + name;
    }

    /** RFC 4180 : guillemets autour des valeurs contenant une virgule, un guillemet ou un retour a la ligne. */
    private static String escape(String v) {
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
