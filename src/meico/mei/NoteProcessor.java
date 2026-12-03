package meico.mei;

import nu.xom.Element;

/**
 * The NoteProcessor processes notes and chords within the current conversion.
 * Here, it interfaces the needed function to get notes and chords be processed.
 * Thereby, it gives other processors (e.g. OrnamentProcessor) the possibility to process notes/chords if needed.
 * @author Lars Engeln
 */
public interface NoteProcessor {
    /**
     * Processes an MEI note during conversion.
     * @param xmlElement the MEI element to process.
     */
    void processNote(Element xmlElement);
    /**
     * Processes an MEI chord during conversion.
     * @param xmlElement the MEI element to process.
     */
    void processChord(Element xmlElement);
}
