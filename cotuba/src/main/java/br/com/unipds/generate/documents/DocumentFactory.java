package br.com.unipds.generate.documents;

import br.com.unipds.generate.enums.BookExtensionType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class DocumentFactory {

    private static final Map<String, Supplier<DocumentFile>> registry = new HashMap<>();

    static {
        registry.put("pdf", PdfFile::new);
        registry.put("epub", EpubFile::new);
    }

    public static DocumentFile create(String type) {
        validateType(type);
        return registry.get(type.toLowerCase()).get();
    }

    private static void validateType(String type) {
        if (!BookExtensionType.has(type)) {
            throw new RuntimeException("It is not possible to generate a document of this type %s".formatted(type));
        }
    }
}
