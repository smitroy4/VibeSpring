package dev.vibespring.parser;

/**
 * Creates parsers and serializers for a metadata format.
 */
public final class ParserFactory {

    private ParserFactory() {
    }

    /**
     * Creates a parser for the given format.
     *
     * @param format the format
     * @return the parser
     */
    public static ProjectParser parser(MetadataFormat format) {
        return switch (format) {
            case JSON -> new JsonProjectParser();
            case YAML -> new YamlProjectParser();
        };
    }
}
