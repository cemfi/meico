package meico.mei;

import meico.mpm.elements.Performance;
import meico.msm.elements.MsmNoteElement;
import nu.xom.Element;

import java.util.ArrayList;
import java.util.HashMap;


/**
 * The ConversionContext interfaces all needed access for Processors to perform their conversions.
 * @author Lars Engeln
 */
public interface ConversionContext {
    /**
     * Returns the part currently being converted.
     * @return the current part element.
     */
    Element getCurrentPart();
    /**
     * Returns the performance currently being converted.
     * @return the current performance.
     */
    Performance getCurrentPerformance();
    /**
     * Returns the index of converted notes and chords by MEI ID.
     * @return a map from MEI IDs to note and chord elements.
     */
    HashMap<String, Element> getAllNotesAndChords();

    /**
     * Computes the timing data for a control event in the current MSM part.
     * @param event the control event to time.
     * @param msmPartContext the MSM part context used to resolve its timing.
     * @return the computed event timing data.
     */
    ArrayList<Object> computeControlEventTiming(Element event, Element msmPartContext);
    /**
     * Converts an MEI note to its corresponding MSM note.
     * @param meiNote the MEI note to convert.
     * @return the corresponding MSM note.
     */
    MsmNoteElement meiNote2MsmNote(MeiElementHelper meiNote);
}
