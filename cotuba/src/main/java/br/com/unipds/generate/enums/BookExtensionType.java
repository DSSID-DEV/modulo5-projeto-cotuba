package br.com.unipds.generate.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum BookExtensionType {

    PDF("pdf"),
    EPUB("epub");

    private String name;

    public static boolean has(String type) {
        return Arrays.stream(BookExtensionType.values())
                .anyMatch(extensionType -> extensionType.getName().equalsIgnoreCase(type) ||
                        extensionType.name().equalsIgnoreCase(type)        );
    }

    public static BookExtensionType from(String format) {
        if (format.isBlank()) return PDF;
       return Arrays.stream(BookExtensionType.values())
               .filter(type -> type.getName().equalsIgnoreCase(format)
                       || type.name().equalsIgnoreCase(format))
               .findFirst()
               .orElseThrow(() -> new IllegalArgumentException("Formato do ebook inválido: " + format));
    }
}
