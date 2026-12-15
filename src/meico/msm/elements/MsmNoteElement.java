package meico.msm.elements;

import meico.mei.Helper;
import meico.xml.RichElement;
import nu.xom.Element;

import java.util.*;

/**
 * This helper-class is an object-oriented wrapper of some `Helper` function. It is meant as easy access of MSM (note) element data without fully supporting all MSM features.
 * @author Lars Engeln
 */
public class MsmNoteElement extends RichElement {

    /**
     * constructor from XML element
     * @param element XML element to inspect or process
     */
    public MsmNoteElement(Element element) {
        super(element);
    }

    /**
     * constructor from XML element with option for deep copy
     * @param element XML element to inspect or process
     * @param deepCopy whether to copy the contents rather than only the element
     */
    public MsmNoteElement(Element element, boolean deepCopy) {
        super(element, deepCopy);
    }

    /**
     * constructor from local name
     * @param localName local name of the XML element
     */
    public MsmNoteElement(String localName)  {
        super(localName);
    }

    /**
     * returns the date
     * @return note onset in ticks
     */
    public Double getDate() {
        return getAsDouble("date");
    }

    /**
     * returns the pitchname
     * @return notated pitch name
     */
    public String getNoteName() {
        return get("pitchname");
    }

    /**
     * returns the duration
     * @return duration of the note in ticks
     */
    public Double getDuration() {
        return getAsDouble("duration");
    }

    /**
     * returns the octave
     * @return notated octave number
     */
    public Double getOctave() {
        return getAsDouble("octave");
    }

    /**
     * returns the duration in Milliseconds by using "milliseconds.date"-"milliseconds.date.end"
     * @return rendered duration in milliseconds
     */
    public Double getMillisecondsDuration() {
        return getMillisecondsEnd() - getMillisecondsDate();
    }

    /**
     * returns "milliseconds.date"
     * @return rendered onset in milliseconds
     */
    public Double getMillisecondsDate() {
        return getAsDouble("milliseconds.date");
    }

    /**
     * returns "milliseconds.date.end"
     * @return rendered end time in milliseconds
     */
    public Double getMillisecondsEnd() {
        return getAsDouble("milliseconds.date.end");
    }

    /**
     * compares this note to another note and returns true if they have the same pitchname and octave, false otherwise
     * @param note note to process
     * @return true if both elements have the same pitch name and octave
     */
    public boolean isSameNote(MsmNoteElement note) {
        if (note == null) return false;
        if (!this.getNoteName().equals(note.getNoteName())) return false;
        if (!this.getOctave().equals(note.getOctave())) return false;
        return true;
    }

    /**
     * returns all children as MsmElements
     * @return child elements wrapped as MSM elements in document order
     */
    public ArrayList<MsmNoteElement> getChildrenAsMsmElements() {
        LinkedList<Element> elements = Helper.getAllChildElements(this.element);
        ArrayList<MsmNoteElement> children = new ArrayList<>();
        elements.forEach(elem -> children.add(new MsmNoteElement(elem)));
        return children;
    }
}
