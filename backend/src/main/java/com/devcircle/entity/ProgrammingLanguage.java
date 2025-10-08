package com.devcircle.entity;

/**
 * Enumeration representing programming languages supported by the DevCircle platform.
 * 
 * This enum defines the programming languages that users can work with,
 * including compilation and execution capabilities for each language.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
public enum ProgrammingLanguage {
    
    /**
     * Java programming language.
     */
    JAVA("Java", "java", new String[]{".java"}, true, false, "11"),
    
    /**
     * Python programming language.
     */
    PYTHON("Python", "python", new String[]{".py"}, false, true, "3.9"),
    
    /**
     * JavaScript programming language.
     */
    JAVASCRIPT("JavaScript", "javascript", new String[]{".js", ".mjs"}, false, true, "ES2022"),
    
    /**
     * TypeScript programming language.
     */
    TYPESCRIPT("TypeScript", "typescript", new String[]{".ts"}, true, false, "5.0"),
    
    /**
     * C++ programming language.
     */
    CPP("C++", "cpp", new String[]{".cpp", ".cc", ".cxx"}, true, false, "17"),
    
    /**
     * C programming language.
     */
    C("C", "c", new String[]{".c"}, true, false, "C11"),
    
    /**
     * C# programming language.
     */
    CSHARP("C#", "csharp", new String[]{".cs"}, true, false, ".NET 7"),
    
    /**
     * Go programming language.
     */
    GO("Go", "go", new String[]{".go"}, true, false, "1.21"),
    
    /**
     * Rust programming language.
     */
    RUST("Rust", "rust", new String[]{".rs"}, true, false, "1.70"),
    
    /**
     * PHP programming language.
     */
    PHP("PHP", "php", new String[]{".php"}, false, true, "8.2"),
    
    /**
     * Ruby programming language.
     */
    RUBY("Ruby", "ruby", new String[]{".rb"}, false, true, "3.2"),
    
    /**
     * Swift programming language.
     */
    SWIFT("Swift", "swift", new String[]{".swift"}, true, false, "5.8"),
    
    /**
     * Kotlin programming language.
     */
    KOTLIN("Kotlin", "kotlin", new String[]{".kt"}, true, false, "1.8"),
    
    /**
     * Scala programming language.
     */
    SCALA("Scala", "scala", new String[]{".scala"}, true, false, "2.13"),
    
    /**
     * R programming language.
     */
    R("R", "r", new String[]{".r", ".R"}, false, true, "4.3"),
    
    /**
     * HTML markup language.
     */
    HTML("HTML", "html", new String[]{".html", ".htm"}, false, false, "HTML5"),
    
    /**
     * CSS stylesheet language.
     */
    CSS("CSS", "css", new String[]{".css"}, false, false, "CSS3"),
    
    /**
     * SQL query language.
     */
    SQL("SQL", "sql", new String[]{".sql"}, false, true, "ANSI SQL"),
    
    /**
     * Shell scripting language.
     */
    SHELL("Shell", "shell", new String[]{".sh", ".bash"}, false, true, "Bash 5.0"),
    
    /**
     * PowerShell scripting language.
     */
    POWERSHELL("PowerShell", "powershell", new String[]{".ps1"}, false, true, "7.0"),
    
    /**
     * JSON data format.
     */
    JSON("JSON", "json", new String[]{".json"}, false, false, "JSON"),
    
    /**
     * XML markup language.
     */
    XML("XML", "xml", new String[]{".xml"}, false, false, "XML 1.0"),
    
    /**
     * YAML data serialization standard.
     */
    YAML("YAML", "yaml", new String[]{".yml", ".yaml"}, false, false, "YAML 1.2"),
    
    /**
     * Markdown markup language.
     */
    MARKDOWN("Markdown", "markdown", new String[]{".md", ".markdown"}, false, false, "CommonMark"),
    
    /**
     * Plain text files.
     */
    TEXT("Plain Text", "text", new String[]{".txt"}, false, false, "UTF-8");

    private final String displayName;
    private final String identifier;
    private final String[] fileExtensions;
    private final boolean compilable;
    private final boolean interpretable;
    private final String version;

    /**
     * Constructor for ProgrammingLanguage enum.
     * 
     * @param displayName The human-readable name for the language
     * @param identifier The internal identifier for the language
     * @param fileExtensions Array of file extensions associated with the language
     * @param compilable Whether the language supports compilation
     * @param interpretable Whether the language supports interpretation
     * @param version The version or standard of the language
     */
    ProgrammingLanguage(String displayName, String identifier, String[] fileExtensions, 
                       boolean compilable, boolean interpretable, String version) {
        this.displayName = displayName;
        this.identifier = identifier;
        this.fileExtensions = fileExtensions;
        this.compilable = compilable;
        this.interpretable = interpretable;
        this.version = version;
    }

    /**
     * Gets the display name of the language.
     * 
     * @return The human-readable language name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the internal identifier of the language.
     * 
     * @return The language identifier
     */
    public String getIdentifier() {
        return identifier;
    }

    /**
     * Gets the file extensions associated with the language.
     * 
     * @return Array of file extensions
     */
    public String[] getFileExtensions() {
        return fileExtensions.clone();
    }

    /**
     * Checks if the language supports compilation.
     * 
     * @return true if the language is compilable
     */
    public boolean isCompilable() {
        return compilable;
    }

    /**
     * Checks if the language supports interpretation.
     * 
     * @return true if the language is interpretable
     */
    public boolean isInterpretable() {
        return interpretable;
    }

    /**
     * Checks if the language supports execution (compilation or interpretation).
     * 
     * @return true if the language is executable
     */
    public boolean isExecutable() {
        return compilable || interpretable;
    }

    /**
     * Gets the version or standard of the language.
     * 
     * @return The language version
     */
    public String getVersion() {
        return version;
    }

    /**
     * Finds a programming language by file extension.
     * 
     * @param extension The file extension (with or without dot)
     * @return The matching language, or TEXT if no match found
     */
    public static ProgrammingLanguage getByExtension(String extension) {
        String normalizedExtension = extension.startsWith(".") ? extension : "." + extension;
        
        for (ProgrammingLanguage language : values()) {
            for (String ext : language.fileExtensions) {
                if (ext.equalsIgnoreCase(normalizedExtension)) {
                    return language;
                }
            }
        }
        
        return TEXT; // Default to plain text
    }

    /**
     * Finds a programming language by identifier.
     * 
     * @param identifier The language identifier
     * @return The matching language, or null if not found
     */
    public static ProgrammingLanguage getByIdentifier(String identifier) {
        for (ProgrammingLanguage language : values()) {
            if (language.identifier.equalsIgnoreCase(identifier)) {
                return language;
            }
        }
        return null;
    }

    /**
     * Gets all executable programming languages.
     * 
     * @return Array of executable languages
     */
    public static ProgrammingLanguage[] getExecutableLanguages() {
        return java.util.Arrays.stream(values())
                .filter(ProgrammingLanguage::isExecutable)
                .toArray(ProgrammingLanguage[]::new);
    }

    /**
     * Gets the default programming language for new projects.
     * 
     * @return The default programming language
     */
    public static ProgrammingLanguage getDefault() {
        return JAVASCRIPT;
    }

    /**
     * Gets the MIME type for the language.
     * 
     * @return The MIME type string
     */
    public String getMimeType() {
        switch (this) {
            case JAVA: return "text/x-java-source";
            case PYTHON: return "text/x-python";
            case JAVASCRIPT: return "application/javascript";
            case TYPESCRIPT: return "application/typescript";
            case CPP: case C: return "text/x-c";
            case CSHARP: return "text/x-csharp";
            case HTML: return "text/html";
            case CSS: return "text/css";
            case JSON: return "application/json";
            case XML: return "application/xml";
            case YAML: return "application/x-yaml";
            case MARKDOWN: return "text/markdown";
            default: return "text/plain";
        }
    }
}