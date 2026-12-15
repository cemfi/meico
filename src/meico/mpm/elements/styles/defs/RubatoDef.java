package meico.mpm.elements.styles.defs;

import meico.mei.Helper;
import meico.mpm.Mpm;
import meico.supplementary.KeyValue;
import nu.xom.Attribute;
import nu.xom.Element;

/**
 * This class interfaces MPM rubatoDef elements.
 * @author Axel Berndt
 */
public class RubatoDef extends AbstractDef {
    // the attribute values of the rubatoDef
    private double frameLength = 0.0;
    private double intensity = 1.0;
    private double lateStart = 0.0;
    private double earlyEnd = 1.0;

    /**
     * constructor, creates an empty rubatoDef
     * @param name name of the entry
     * @param frameLength length of the timing or analysis frame
     * @throws Exception if the XML, name, or frame length is missing
     */
    private RubatoDef(String name, double frameLength) throws Exception {
        Element e = new Element("rubatoDef", Mpm.MPM_NAMESPACE);
        e.addAttribute(new Attribute("name", name));
        e.addAttribute(new Attribute("frameLength", "" + frameLength));
        this.parseData(e);
    }

    /**
     * constructor to create a RubatoDef instance from the values
     * @param name name of the entry
     * @param frameLength length of the timing or analysis frame
     * @param intensity strength of the timing or accent change
     * @param lateStart relative position where the timing change starts
     * @param earlyEnd relative position where the timing change ends
     * @throws Exception if the XML, name, or frame length is missing
     */
    private RubatoDef(String name, double frameLength, double intensity, double lateStart, double earlyEnd) throws Exception {
        Element e = new Element("rubatoDef", Mpm.MPM_NAMESPACE);
        e.addAttribute(new Attribute("name", name));
        e.addAttribute(new Attribute("frameLength", "" + frameLength));
        e.addAttribute(new Attribute("intensity", "" + intensity));
        e.addAttribute(new Attribute("lateStart", "" + lateStart));
        e.addAttribute(new Attribute("earlyEnd", "" + earlyEnd));
        this.parseData(e);
    }

    /**
     * contructor to create a RubatoDef instance from the xml
     * @param xml source XML element
     * @throws Exception if the XML, name, or frame length is missing
     */
    private RubatoDef(Element xml) throws Exception {
        this.parseData(xml);
    }

    /**
     * RubatoDef factory
     * @param name name of the entry
     * @param frameLength ornament frame length
     * @return new RubatoDef, or null if creation fails
     */
    public static RubatoDef createRubatoDef(String name, double frameLength) {
        RubatoDef rubatoDef;
        try {
            rubatoDef = new RubatoDef(name, frameLength);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return rubatoDef;
    }

    /**
     * RubatoDef factory
     * @param name name of the entry
     * @param frameLength length of the timing or analysis frame
     * @param intensity strength of the timing or accent change
     * @param lateStart relative position where the timing change starts
     * @param earlyEnd relative position where the timing change ends
     * @return new RubatoDef, or null if creation fails
     */
    public static RubatoDef createRubatoDef(String name, double frameLength, double intensity, double lateStart, double earlyEnd) {
        RubatoDef rubatoDef;
        try {
            rubatoDef = new RubatoDef(name, frameLength, intensity, lateStart, earlyEnd);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return rubatoDef;
    }

    /**
     * RubatoDef factory
     * @param xml XML element defining the RubatoDef
     * @return new RubatoDef, or null if creation fails
     */
    public static RubatoDef createRubatoDef(Element xml) {
        RubatoDef rubatoDef;
        try {
            rubatoDef = new RubatoDef(xml);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return rubatoDef;
    }

    /**
     * set the data of this object, this parses the xml element and generates the according data structure
     * @param xml source XML element
     */
    @Override
    protected void parseData(Element xml) throws Exception {
        super.parseData(xml);

        // make sure that this element is really a "rubatoDef" element
        if (!this.getXml().getLocalName().equals("rubatoDef")) {
            this.getXml().setLocalName("rubatoDef");
        }

        Attribute frameLength = Helper.getAttribute("frameLength", this.getXml());  // the frameLength attribute is also mandatory
        if (frameLength == null)                                            // if it is missing
            throw new Exception("Cannot generate RubatoDef object. Missing attribute frameLength.");

        Attribute intensity = Helper.getAttribute("intensity", this.getXml());      // get the intensity attribute
        if (intensity == null) {                                            // if missing
            intensity = new Attribute("intensity", "" + this.intensity);    // generate a default one
            this.getXml().addAttribute(intensity);
        } else {
            intensity.setValue("" + RubatoDef.ensureIntensityBoundaries(Double.parseDouble(intensity.getValue())));
        }

        Attribute lateStart = Helper.getAttribute("lateStart", this.getXml());      // get lateStart attribute
        if (lateStart == null) {                                            // if missing
            lateStart = new Attribute("lateStart", "" + this.lateStart);    // generate a default one
            this.getXml().addAttribute(lateStart);
        }
        Attribute earlyEnd = Helper.getAttribute("earlyEnd", this.getXml());        // get earlyEnd attribute
        if (earlyEnd == null) {                                             // if missing
            earlyEnd = new Attribute("earlyEnd", "" + this.earlyEnd);       // generate a default one
            this.getXml().addAttribute(earlyEnd);
        }
        KeyValue<Double, Double> le = RubatoDef.ensureLateStartEarlyEndBoundaries(Double.parseDouble(lateStart.getValue()), Double.parseDouble(earlyEnd.getValue()));
        lateStart.setValue("" + le.getKey());
        earlyEnd.setValue("" + le.getValue());

        // set the values
        this.frameLength = Double.parseDouble(frameLength.getValue());
        this.intensity = Double.parseDouble(intensity.getValue());
        this.lateStart = le.getKey();
        this.earlyEnd = le.getValue();
    }

    /**
     * create a deep copy of this
     * @return a deep copy of this RubatoDef
     */
    @Override
    public RubatoDef clone() {
        Element xmlCopy = this.getXml().copy();
        return RubatoDef.createRubatoDef(xmlCopy);
    }

    /**
     * access the frameLength attribute
     * @return length of the rubato frame
     */
    public double getFrameLength() {
        return frameLength;
    }

    /**
     * set the frameLength attribute
     * @param frameLength length of the timing or analysis frame
     */
    public void setFrameLength(double frameLength) {
        this.frameLength = Math.max(frameLength, 0.0);
        this.getXml().getAttribute("frameLength").setValue("" + this.frameLength);
    }

    /**
     * access intensity attribute
     * @return strength of the rubato effect
     */
    public double getIntensity() {
        return intensity;
    }

    /**
     * set the intensity attribute
     * @param intensity strength of the timing or accent change
     */
    public void setIntensity(double intensity) {
        this.intensity = RubatoDef.ensureIntensityBoundaries(intensity);
        this.getXml().getAttribute("intensity").setValue(Double.toString(this.intensity));
    }

    /**
     * access lateStart attribute
     * @return relative position where the rubato effect starts
     */
    public double getLateStart() {
        return lateStart;
    }

    /**
     * set lateStart attribute
     * @param lateStart relative position where the timing change starts
     */
    public void setLateStart(double lateStart) {
        if (lateStart >= this.earlyEnd) {                // if lateStart is greater than earlyEnd
            System.err.println("Setting lateStart >= earlyEnd is not allowed.");
            return;
        }
        if (lateStart < 0.0) {
            System.err.println("Invalid rubato lateStart < 0.0 is set to 0.0.");
            lateStart = 0.0;
        }
        this.lateStart = lateStart;
        this.getXml().getAttribute("lateStart").setValue(Double.toString(this.lateStart));
    }

    /**
     * access earlyEnd attribute
     * @return relative position where the rubato effect ends
     */
    public double getEarlyEnd() {
        return earlyEnd;
    }

    /**
     * set earlyEnd attribute
     * @param earlyEnd relative position where the timing change ends
     */
    public void setEarlyEnd(double earlyEnd) {
        if (this.lateStart >= earlyEnd) {                // if lateStart is greater than earlyEnd
            System.err.println("Setting earlyEnd <= lateStart is not allowed.");
            return;
        }
        if (earlyEnd > 1.0) {
            System.err.println("Invalid rubato earlyEnd > 1.0 is set to 1.0.");
            earlyEnd = 1.0;
        }
        this.earlyEnd = earlyEnd;
        this.getXml().getAttribute("earlyEnd").setValue(Double.toString(this.earlyEnd));
    }

    /**
     * set lateStart and earlyEnd at once
     * @param lateStart relative position where the timing change starts
     * @param earlyEnd relative position where the timing change ends
     */
    public void setLateStartAndEarlyEnd(double lateStart, double earlyEnd) {
        KeyValue<Double, Double> le = RubatoDef.ensureLateStartEarlyEndBoundaries(lateStart, earlyEnd);

        this.earlyEnd = le.getValue();
        this.getXml().getAttribute("earlyEnd").setValue(Double.toString(this.earlyEnd));

        this.lateStart = le.getKey();
        this.getXml().getAttribute("lateStart").setValue(Double.toString(this.lateStart));
    }

    /**
     * make sure that intensity has avalid value
     * @param intensity strength of the timing or accent change
     * @return corrected positive intensity
     */
    private static double ensureIntensityBoundaries(double intensity) {
        if (intensity == 0.0) {
            System.err.println("Invalid rubato intensity = 0.0 is set to 0.01.");
            return 0.01;
        }
        if (intensity < 0.0) {
            System.err.println("Invalid rubato intensity < 0.0 is inverted.");
            return intensity * -1.0;
        }
        return intensity;
    }

    /**
     * ensure validity and consistency of lateStart and earlyEnd
     * @param lateStart relative position where the timing change starts
     * @param earlyEnd relative position where the timing change ends
     * @return corrected start and end positions, in that order
     */
    private static KeyValue<Double, Double> ensureLateStartEarlyEndBoundaries(Double lateStart, Double earlyEnd) {
        KeyValue<Double, Double> le = new KeyValue<>(lateStart, earlyEnd);
        if ((lateStart != null) && (lateStart < 0.0)) {
            System.err.println("Invalid rubato lateStart < 0.0 is set to 0.0.");
            le.setKey(0.0);
        }
        if ((earlyEnd != null) && (earlyEnd > 1.0)) {
            System.err.println("Invalid rubato earlyEnd > 1.0 is set to 1.0.");
            le.setValue(1.0);
        }
        if ((lateStart != null) && (earlyEnd != null) && (lateStart >= earlyEnd)) {
            System.err.println("Invalid rubato lateStart >= earlyEnd, setting them to 0.0 and 1.0.");
            le.setKey(0.0);
            le.setValue(1.0);
        }
        return le;
    }

}
