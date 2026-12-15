package meico.mpm;

import meico.mei.Helper;
import meico.mpm.elements.metadata.Author;
import meico.mpm.elements.metadata.Comment;
import meico.mpm.elements.metadata.Metadata;
import meico.mpm.elements.Performance;
import meico.mpm.elements.metadata.RelatedResource;
import meico.msm.AbstractMsm;
import nu.xom.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;

/**
 * This class holds data in mpm format (Music Performance Markup).
 * @author Axel Berndt.
 */

public class Mpm extends AbstractMsm {
    public static final String MPM_NAMESPACE                    = "http://www.cemfi.de/mpm/ns/1.0";

    // type constants of style definitions in the header environment, the application may create and process more style types by addressing them with their local name
    public static final String ARTICULATION_STYLE               = "articulationStyles";
    public static final String ORNAMENTATION_STYLE              = "ornamentationStyles";
    public static final String DYNAMICS_STYLE                   = "dynamicsStyles";
    public static final String METRICAL_ACCENTUATION_STYLE      = "metricalAccentuationStyles";
    public static final String TEMPO_STYLE                      = "tempoStyles";
    public static final String RUBATO_STYLE                     = "rubatoStyles";

    // map type constants that occur in the dated environment, the application may create and process more map types by addressing them with their local name
    public static final String ARTICULATION_MAP                 = "articulationMap";
    public static final String ORNAMENTATION_MAP                = "ornamentationMap";
    public static final String DYNAMICS_MAP                     = "dynamicsMap";
    public static final String METRICAL_ACCENTUATION_MAP        = "metricalAccentuationMap";
    public static final String TEMPO_MAP                        = "tempoMap";
    public static final String RUBATO_MAP                       = "rubatoMap";
    public static final String ASYNCHRONY_MAP                   = "asynchronyMap";
    public static final String IMPRECISION_MAP                  = "imprecisionMap";
    public static final String IMPRECISION_MAP_TIMING           = "imprecisionMap.timing";
    public static final String IMPRECISION_MAP_DYNAMICS         = "imprecisionMap.dynamics";
    public static final String IMPRECISION_MAP_TONEDURATION     = "imprecisionMap.toneduration";
    public static final String IMPRECISION_MAP_TUNING           = "imprecisionMap.tuning";

    private Metadata metadata = null;
    private final ArrayList<Performance> performances = new ArrayList<>();

    /**
     * Constructor. Be aware that this is not a valid MPM document until a first Performance has been added!
     */
    public Mpm() {
        super();
        this.init(); // create a plain empty xml structure
    }

    /**
     * constructor
     *
     * @param mpm mpm document of which to instantiate the Mpm object
     */
    public Mpm(Document mpm) {
        super(mpm);
        this.parseData();
    }

    /**
     * constructor
     *
     * @param file mpm file to be read
     * @throws IOException if an I/O error occurs while reading the input
     * @throws ParsingException if the input cannot be parsed as XML
     * @throws SAXException if a SAX parser cannot be initialized
     * @throws ParserConfigurationException if a parser with the required settings cannot be created
     */
    public Mpm(File file) throws IOException, ParsingException, SAXException, ParserConfigurationException {
        super(file);
        this.parseData();
    }

    /**
     * constructor
     * @param file input file
     * @param validate whether to validate the XML against the schema
     * @param schema can be null
     * @throws IOException if an I/O error occurs while reading the input
     * @throws ParsingException if the input cannot be parsed as XML
     * @throws SAXException if a SAX parser cannot be initialized
     * @throws ParserConfigurationException if a parser with the required settings cannot be created
     */
    public Mpm(File file, boolean validate, URL schema) throws IOException, ParsingException, SAXException, ParserConfigurationException {
        super(file, validate, schema);
        this.parseData();
    }

    /**
     * constructor
     * @param xml xml code as UTF8 String
     * @throws IOException if an I/O error occurs while reading the input
     * @throws ParsingException if the input cannot be parsed as XML
     * @throws ParserConfigurationException if a parser with the required settings cannot be created
     * @throws SAXException if a SAX parser cannot be initialized
     */
    public Mpm(String xml) throws IOException, ParsingException, ParserConfigurationException, SAXException {
        super(xml);
        this.parseData();
    }

    /**
     * constructor
     * @param xml xml code as UTF8 String
     * @param validate validate the code?
     * @param schema can be null
     * @throws IOException if an I/O error occurs while reading the input
     * @throws ParsingException if the input cannot be parsed as XML
     * @throws ParserConfigurationException if a parser with the required settings cannot be created
     * @throws SAXException if a SAX parser cannot be initialized
     */
    public Mpm(String xml, boolean validate, URL schema) throws IOException, ParsingException, ParserConfigurationException, SAXException {
        super(xml, validate, schema);
        this.parseData();
    }

    /**
     * constructor
     * @param inputStream read from this input stream
     * @throws IOException if an I/O error occurs while reading the input
     * @throws ParsingException if the input cannot be parsed as XML
     */
    public Mpm(InputStream inputStream) throws IOException, ParsingException {
        super(inputStream);
        this.parseData();
    }

    /**
     * constructor
     * @param inputStream read from this input stream
     * @param validate whether to validate the XML against the schema
     * @param schema can be null
     * @throws IOException if an I/O error occurs while reading the input
     * @throws ParsingException if the input cannot be parsed as XML
     */
    public Mpm(InputStream inputStream, boolean validate, URL schema) throws IOException, ParsingException {
        super(inputStream, validate, schema);
        this.parseData();
    }

    /**
     * An Mpm factory. Be aware that this is not a valid MPM document until a first Performance has been added!
     * @return new Mpm
     */
    public static Mpm createMpm() {
        return new Mpm();
    }

    /**
     * this parses the xml data and generates Performance objects from it that go into the performances ArrayList
     */
    private void parseData() {
//        System.out.println("Parsing MPM data ...");

        // parse the metadata
        Element metadata = Helper.getFirstChildElement("metadata", this.getRootElement());
        if (metadata != null)
            this.metadata = Metadata.createMetadata(metadata);

        // parse the performances
        LinkedList<Element> perfs = Helper.getAllChildElements("performance", this.getRootElement());
//        System.out.println(perfs.size() + " performances found.");

        for (Element perf : perfs) {                                        // go through all performance elements
            Performance p = Performance.createPerformance(perf);            // generate an instance of class Performance from it
            if (p == null)
                continue;
            this.performances.add(p);
        }
    }

    /**
     * a helper method for the constructor Mpm(), it create an initial mpm document with a root and a relatedResources element
     * @return root element
     */
    private Element init() {
        Element root = new Element("mpm", Mpm.MPM_NAMESPACE);    // the second string defines the namespace
//        this.relatedResources = new Element("relatedResources", Mpm.MPM_NAMESPACE);
//        root.appendChild(this.relatedResources);
        this.data = new Document(root);
        return root;
    }

    /**
     * check whether the given name is in the Mpm namespace
     * @param elementName local name of the XML element
     * @return true if the local name is recognized as an MPM element
     */
    public boolean isInNamespace(String elementName) {
        switch (elementName) {
            case "mpm":

            case "metadata":
            case "author":
            case "comment":
            case "relatedResources":
            case "resource":

            case "performance":
            case "global":
            case "part":
            case "header":
            case "styleDef":
            case Mpm.ARTICULATION_STYLE:
            case "articulationDef":
            case Mpm.DYNAMICS_STYLE:
            case "dynamicsDef":
            case Mpm.METRICAL_ACCENTUATION_STYLE:
            case "accentuationPatternDef":
            case "accentuation ":
            case Mpm.ORNAMENTATION_STYLE:
            case "ornamentDef":
            case "temporalSpread":
            case "dynamcisGradient":
            case Mpm.RUBATO_STYLE:
            case "rubatoDef":
            case Mpm.TEMPO_STYLE:
            case "tempoDef":

            case "dated":
            case "style":
            case Mpm.ARTICULATION_MAP:
            case "articulation":
            case Mpm.ASYNCHRONY_MAP:
            case "asynchrony":
            case Mpm.DYNAMICS_MAP:
            case "dynamics":
            case Mpm.IMPRECISION_MAP:
            case Mpm.IMPRECISION_MAP_DYNAMICS:
            case Mpm.IMPRECISION_MAP_TIMING:
            case Mpm.IMPRECISION_MAP_TONEDURATION:
            case Mpm.IMPRECISION_MAP_TUNING:
            case "distribution.uniform":
            case "distribution.gaussian":
            case "distribution.triangular":
            case "distribution.correlated.brownianNoise":
            case "distribution.correlated.compensatingTriangle":
            case "distribution.list":
            case "measurement":
            case Mpm.METRICAL_ACCENTUATION_MAP:
            case "accentuationPattern":
            case Mpm.ORNAMENTATION_MAP:
            case "ornament":
            case Mpm.RUBATO_MAP:
            case "rubato":
            case Mpm.TEMPO_MAP:
            case "tempo":
                return true;
        }
        return false;
    }

    /**
     * add metadata to the MPM
     * @param author an Author object or null
     * @param comment a Comment object or null
     * @param relatedResources related resources to add.
     * @return success
     */
    public boolean addMetadata(Author author, Comment comment, Collection<RelatedResource> relatedResources) {
        if (this.metadata != null) {
            if (author != null)
                this.metadata.addAuthor(author);
            if (comment != null)
                this.metadata.addComment(comment);
            if (relatedResources != null) {
                for (RelatedResource resource : relatedResources)
                    this.metadata.addRelatedResource(resource);
            }
            return true;
        }

        this.metadata = Metadata.createMetadata(author, comment, relatedResources);
        if (this.metadata == null)
            return false;

        this.getRootElement().appendChild(this.metadata.getXml());
        return true;
    }

    /**
     * remove the complete metadata part from this MPM
     */
    public void removeMetadata() {
        this.getRootElement().removeChild(this.metadata.getXml());
//        this.metadata.getXml().detach();
        this.metadata = null;
    }

    /**
     * a getter to access the metadata of this MPM
     * @return associated metadata, or null if none is set
     */
    public Metadata getMetadata() {
        return this.metadata;
    }

    /**
     * get the number of performances in this mpm
     * @return number of performances in the document
     */
    public int size() {
        return this.performances.size();
    }

    /**
     * Get a performance by name.
     * If the mpm holds more than one performance with this name, this method will return only the first. Use getAllPerformances() to access all performances and find the right one.
     * @param name name of the entry
     * @return performance or null if there is no performance with this name
     */
    public Performance getPerformance(String name) {
        for (Performance p : this.performances) {
            if (p.getName().equals(name))
                return p;
        }
        return null;
    }

    /**
     * access a performance by index
     * @param i zero-based index
     * @return performance at the given index, or null if the index is out of bounds
     */
    public Performance getPerformance(int i) {
        if (i >= this.performances.size())
            return null;
        return this.performances.get(i);
    }

    /**
     * this returns all performances in this mpm as an ArrayList
     * @return performances stored in the document
     */
    public ArrayList<Performance> getAllPerformances() {
        return this.performances;
    }

    /**
     * add a performance to this mpm, but caution: if another performance with the same name exists already in this mpm, accessing it via getPerformance(name) will return only the first in the list
     * @param performance performance whose instructions are used
     * @return success
     */
    public boolean addPerformance(Performance performance) {
        if (performance == null)
            return false;
        this.getRootElement().appendChild(performance.getXml());
        return this.performances.add(performance);
    }

    /**
     * generate a performance and add it to this mpm, but caution: if another performance with the same name exists already in this mpm, accessing it via getPerformance(name) will return only the first in the list
     * @param name name of the entry
     * @return added performance, or null if none was added
     */
    public Performance addPerformance(String name) {
        Performance performance = Performance.createPerformance(name);
        if (performance == null)
            return null;
        this.addPerformance(performance);
        return performance;
    }

    /**
     * remove all performances with the specified name from this mpm
     * @param name name of the entry
     */
    public void removePerformance(String name) {
        for (Performance p : this.performances) {               // all performances
            if (p.getName().equals(name)) {                     // with this name
                this.performances.remove(p);                    // get removed
                this.getRootElement().removeChild(p.getXml());  // also from the xml structure
//                p.getXml().detach();
            }
        }
    }

    /**
     * remove the specified performance from this mpm
     * @param performance performance whose instructions are used
     */
    public void removePerformance(Performance performance) {
        if (this.performances.remove(performance)) {                    // if the performance was in this mpm and could be removed from the performances list
            this.getRootElement().removeChild(performance.getXml());    // it can be removed from the xml structure
//            performance.getXml().detach();
        }
    }

    /**
     * writes the mpm document to an mpm file at this.file (it must be != null);
     * if there is already an msm file with this name, it is replaces!
     *
     * @return true if success, false if an error occured
     */
    public boolean writeMpm() {
        return this.writeFile();
    }

    /**
     * writes the mpm document to a file (filename should include the path and the extension .mpm)
     *
     * @param filename filename string; it should include the path and the extension .mpm
     * @return true if success, false if an error occured
     */
    public synchronized boolean writeMpm(String filename) {
        return this.writeFile(filename);
    }
}
