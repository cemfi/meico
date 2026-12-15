package meico.msm;

import meico.mei.Helper;
import meico.xml.RichElement;
import nu.xom.Attribute;
import nu.xom.Element;

import java.util.*;

/**
 * This class is an object-oriented wrapper of some Helper function. It is meant as easy access of MSM element data.
 * @author Lars Engeln
 */
public class MsmElement extends RichElement {

    /**
     * constructor from XML element
     * @param element XML element to inspect or process
     */
    public MsmElement(Element element) {
        super(element);
    }

    /**
     * constructor from XML element with option for deep copy
     * @param element XML element to inspect or process
     * @param deepCopy whether to copy the contents rather than only the element
     */
    public MsmElement(Element element, boolean deepCopy) {
        super(element, deepCopy);
    }
    /**
     * constructor from local name
     * @param localName local name of the XML element
     */
    public MsmElement(String localName)  {
        super(localName);
    }

    /**
     * creates a new id for the element and assigns it to the element. The new id is generated using the Helper.addUUID function.
     * @return new XML ID assigned to the element
     */
    public String createNewId() {
        this.id = Helper.addUUID(this.element, true, true);
        return getId();
    }

    /**
     * returns the date
     * @return onset in ticks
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
     * @return duration in ticks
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
     * compares this note to another note and returns true if they have the same pitchname and octave, false otherwise
     * @param note note to process
     * @return true if both elements have the same pitch name and octave
     */
    public boolean isSameNote(MsmElement note) {
        if (note == null) return false;
        if (!this.getNoteName().equals(note.getNoteName())) return false;
        if (!this.getOctave().equals(note.getOctave())) return false;
        return true;
    }

    /**
     * returns all children as MsmElements
     * @return child elements wrapped as MSM elements in document order
     */
    public ArrayList<MsmElement> getChildrenAsMsmElements() {
        LinkedList<Element> elements = Helper.getAllChildElements(this.element);
        ArrayList<MsmElement> children = new ArrayList<>();
        elements.forEach(elem -> children.add(new MsmElement(elem)));
        return children;
    }
}
