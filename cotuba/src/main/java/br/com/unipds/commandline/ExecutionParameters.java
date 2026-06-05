package br.com.unipds.commandline;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.nio.file.Path;

@Getter
@AllArgsConstructor
public class ExecutionParameters {

    private Path dosMDDirectory;
    private String bookExtensionType;
    private Path outputFile;
    private boolean verboseMode;
}
