package meico.mei;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.thaiopensource.relaxng.jaxp.XMLSyntaxSchemaFactory;
import meico.mpm.elements.maps.GenericMap;
import net.sf.saxon.s9api.*;
import net.sf.saxon.s9api.Serializer;
import nu.xom.*;
import org.xml.sax.SAXException;

import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;

/**
 * This class is used for mei to msm conversion to hold temporary data, used in class Mei.
 * It contains functionality that is also useful in other (mostly XML-related) contexts.
 * @author Axel Berndt.
 */
public class Helper {
    /**
     * This method validates a file against a schema. If the validation fails it throws an exception.
     * @param file input file
     * @param schema URL of the validation schema
     * @throws SAXException if the XML fails validation or the schema cannot be parsed
     * @throws IOException if the schema or XML input cannot be read
     */
    public static void validateAgainstSchema(File file, URL schema) throws SAXException, IOException {
        (new XMLSyntaxSchemaFactory()).newSchema(schema).newValidator().validate(new StreamSource(file));  // create a new validator with the schema and validate the file, if this fails, it throws an exception
    }

    /**
     * This method validates an xml string against a schema. If the validation fails it throws an exception.
     * @param xml XML text
     * @param schema URL of the validation schema
     * @throws SAXException if the XML fails validation or the schema cannot be parsed
     * @throws IOException if the schema or XML input cannot be read
     */
    public static void validateAgainstSchema(String xml, URL schema) throws SAXException, IOException {
        (new XMLSyntaxSchemaFactory()).newSchema(schema).newValidator().validate(new StreamSource(new StringReader(xml)));  // create a new validator with the schema and validate the file, if this fails, it throws an exception
    }

    /**
     * find child of parent by id
     * @param parent parent XML element
     * @param id XML ID of the element
     * @return first descendant with the given ID, or null if none exists
     */
    public static Element getFirstDescendantById(Element parent, String id) {
        return getFirstDescendantByAttributeValue(parent, id, "id");
    }

    /**
     * find child in parent where the attribute's value equals value
     * @param parent parent XML element
     * @param value attribute value to match
     * @param attribute name of the XML attribute to match
     * @return first descendant with the matching attribute value, or null if none exists
     */
    public static Element getFirstDescendantByAttributeValue(Element parent, String value, String attribute) {
        LinkedList<Element> children = Helper.getAllChildElements(parent);
        for (int i = 0; i < children.size(); ++i) {
            Element el = children.get(i);
            Attribute attr = Helper.getAttribute(attribute, el);
            if((attr != null) && attr.getValue().equals(value)) {
                return el;
            }
            Element child = getFirstDescendantByAttributeValue(el, value, attribute);
            if(child != null)
                return child;
        }
        return null;
    }

    /**
     * Finds an element in the subtree of the node's parent by its ID.
     * @param node node whose sibling is searched
     * @param id ID of the sibling to find
     * @return matching sibling, or {@code null} if no matching element exists
     */
    public static Element findSibling(Element node, String id) {
        if (node == null || id == null)
            return null;
        return Helper.getFirstDescendantById(Helper.getParentElement(node), id);
    }

    /**
     * get the first child of an xml element
     * @param ofThis XML element to inspect
     * @return first matching child element, or null if none exists
     */
    public static Element getFirstChildElement(Element ofThis) {
        if (ofThis == null)
            return null;

        Elements es = ofThis.getChildElements();
        if (es.size() == 0)
            return null;

        return es.get(0);
    }

    /**
     * XOM's method getFirstChild(String) sometimes doesn't seem to work even though an XPath query finds something. For these situations this method can be used as workaround.
     * @param ofThis XML element to inspect
     * @param localname local name of the XML element
     * @return first matching child element, or null if none exists
     */
    public static Element getFirstChildElement(Element ofThis, String localname) {
        if ((ofThis == null) || localname.isEmpty())
            return null;
        Nodes e = ofThis.query("child::*[local-name()='" + localname + "']");   // find the elements with the localname by an XPath query
        if (e.size() == 0) return null;                                         // if nothing found, return null
        return (Element)e.get(0);                                               // else return the first element
    }

    /**
     * this function became necessary because the XOM methods sometimes do not seem to work for whatever reason
     * @param name local name to match
     * @param ofThis XML element to inspect
     * @return first matching child element, or null if none exists
     */
    public static Element getFirstChildElement(String name, Element ofThis) {
        if (ofThis == null)
            return null;

        for (int i=0; i < ofThis.getChildElements().size(); ++i) {
            if (ofThis.getChildElements().get(i).getLocalName().equals(name)) {
                return ofThis.getChildElements().get(i);
            }
        }
        return null;
    }

    /**
     * this method is an alternative to XOM's getChildElements(String name) which sometimes doesn't seem to work
     * @param name local name to match
     * @param ofThis XML element to inspect
     * @return matching child elements, or null if none are found
     */
    public static LinkedList<Element> getAllChildElements(String name, Element ofThis) {
        if ((ofThis == null) || name.isEmpty())
            return null;
        Nodes e = ofThis.query("child::*[local-name()='" + name + "']");   // find the elements with the localname by an XPath query
        LinkedList<Element> es = new LinkedList<>();
        for (int i = 0; i < e.size(); ++i)
            es.add((Element)e.get(i));
        return es;
    }

    /**
     * Create a flat list of all descendants of a certain name (beginning with ofThis)
     * @param name local name to match
     * @param ofThis XML element to inspect
     * @return descendants with the specified name, or null if the parent is null
     */
    public static LinkedList<Element> getAllDescendantsByName(String name, Element ofThis) {
        if ((ofThis == null) || name.isEmpty())
            return null;
        LinkedList<Element> children = new LinkedList<>();
        for(Element ch : Helper.getAllChildElements(ofThis)) {
            if(ch.getLocalName().equals(name))
                children.add(ch);
            children.addAll(Helper.getAllDescendantsByName(name, ch));
        }
        return children;
    }

    /**
     * Create a flat list of all descendants with a certain attribute (beginning with ofThis)
     * @param attrName name of the XML attribute
     * @param ofThis XML element to inspect
     * @return descendants carrying the attribute, or null if the parent is null
     */
    public static LinkedList<Element> getAllDescendantsWithAttribute(String attrName, Element ofThis) {
        if ((ofThis == null) || attrName.isEmpty())
            return null;
        LinkedList<Element> children = new LinkedList<>();
        for(Element ch : Helper.getAllChildElements(ofThis)) {
            if(ch.getAttribute(attrName) != null)
                children.add(ch);
            children.addAll(Helper.getAllDescendantsWithAttribute(attrName, ch));
        }
        return children;
    }

    /**
     * this method is an alternative to XOM's getChildElements() which sometimes doesn't seem to work
     * @param ofThis XML element to inspect
     * @return matching child elements, or null if none are found
     */
    public static LinkedList<Element> getAllChildElements(Element ofThis) {
        if (ofThis == null)
            return null;
        Nodes e = ofThis.query("child::*");   // find all children ofThis
        LinkedList<Element> es = new LinkedList<>();
        for (int i = 0; i < e.size(); ++i)
            es.add((Element)e.get(i));
        return es;
    }

    /**
     * get the next sibling element of ofThis irrespective of its name
     * @param ofThis XML element to inspect
     * @return next matching sibling element, or null if none exists
     */
    public static Element getNextSiblingElement(Element ofThis) {
        if (ofThis == null)
            return null;

        if (ofThis == ofThis.getDocument().getRootElement())                // if we are at the root of the document
            return null;                                                    // there can be no siblings, hence return null

        int index = ofThis.getParent().indexOf(ofThis);
        int childCount = ofThis.getParent().getChildCount();
        int next = index + 1;
        while (next < childCount) {                                         // skip Text and Comment nodes
            Node candidate = ofThis.getParent().getChild(next);
            if (candidate instanceof Element)
                return (Element) candidate;
            next++;
        }
        return null;
    }

    /**
     * get the next sibling element of ofThis with the given name
     * @param name local name of the next matching sibling
     * @param ofThis XML element to inspect
     * @return next matching sibling element, or null if none exists
     */
    public static Element getNextSiblingElement(String name, Element ofThis) {
        if (ofThis == null)
            return null;

        if (ofThis == ofThis.getDocument().getRootElement())                // if we are at the root of the document
            return null;                                                    // there can be no siblings, hence return null

        Elements es = ((Element)ofThis.getParent()).getChildElements();     // get a list of all siblings
        Element candidate = null;                                           // when going from backward to forward through the list, the elements' name is checked. If it matches with the search name it can be a result candidate

        for (int i = es.size()-1; i >= 0; --i) {                            // go through the list from backward to forward
            if (es.get(i) == ofThis) {                                      // ofThis found
                return candidate;                                           // return the candidate (null if we did not pass an element with a matching name so far)
            }
            if (es.get(i).getLocalName().equals(name)) {                    // found an element with a matching name
                candidate = es.get(i);                                      // keep it as return candidate
            }
        }

        return null;                                                        // ofThis is the final element and has no next sibling
    }

    /**
     * get the previous sibling element of ofThis irrespective of its name
     * @param ofThis XML element to inspect
     * @return previous matching sibling element, or null if none exists
     */
    public static Element getPreviousSiblingElement(Element ofThis) {
        if (ofThis == null)
            return null;

        if (ofThis == ofThis.getDocument().getRootElement())                // if we are at the root of the document
            return null;                                                    // there can be no siblings, hence return null

        int index = ofThis.getParent().indexOf(ofThis);
        int prev = index - 1;
        while (prev >= 0) {                                                 // skip Text and Comment nodes
            Node candidate = ofThis.getParent().getChild(prev);
            if (candidate instanceof Element)
                return (Element) candidate;
            prev--;
        }
        return null;
    }

    /**
     * get the previous sibling element of ofThis with a specific name
     * @param name local name of the previous matching sibling
     * @param ofThis XML element to inspect
     * @return previous matching sibling element, or null if none exists
     */
    public static Element getPreviousSiblingElement(String name, Element ofThis) {
        if (ofThis == null)
            return null;

        if (ofThis == ofThis.getDocument().getRootElement())                // if we are at the root of the document
            return null;                                                    // there can be no siblings, hence return null

        Elements es = ((Element)ofThis.getParent()).getChildElements();     // get a list of all siblings
        Element candidate = null;

        for (int i=0; i < es.size(); ++i) {                                 // go through all siblings starting at the second (the first cannot have a predecessor)
            if (ofThis == es.get(i)) {                                      // if ofThis was found
                return candidate;                                           // the predecessor is the previous sibling
            }
            if (es.get(i).getLocalName().equals(name)) {                    // found an element with a matching name
                candidate = es.get(i);                                      // keep it as return candidate
            }
        }

        return null;                                                        // ofThis is the final element and has no next sibling
    }

    /**
     * Get all previous element Siblings up to ofThis parent of a specific name.
     * List is in order of distance to ofThis.
     * @param name local name to match among preceding siblings
     * @param ofThis XML element to inspect
     * @return sibling elements before the given element
     */
    public static ArrayList<Element> getAllPreviousSiblingElements(String name, Element ofThis) {
        Elements allSiblings = ((Element) ofThis.getParent()).getChildElements();
        ArrayList<Element> prevSiblings = new ArrayList<>();
        for (int i = 0; i < allSiblings.size(); ++i) {
            Element sib = allSiblings.get(i);
            if (!sib.getLocalName().equals(name))   // if not the right name
                continue;                           // continue with the next
            if (sib == ofThis)                      // if we reached the pivot element ofThis
                break;                              // done, all further elements are not previous
            prevSiblings.add(sib);                  // found an element, add it to the list
        }
        return prevSiblings;
    }

    /**
     * check if all provided nodes have the same parent
     * @param nodes XML nodes to inspect
     * @return true if both elements share the same parent
     */
    public static boolean haveSameParent(Nodes nodes) {
        if (nodes == null)
            return false;
        if (nodes.size() < 2)
            return true;

        ParentNode parent = nodes.get(0).getParent();
        for (int i = 1; i < nodes.size(); ++i) {
            if (parent != nodes.get(i).getParent())
                return false;
        }
        return true;
    }

    /**
     * make a comparison of two elements; ignore their child elements
     * @param a first value to compare
     * @param b second value to compare
     * @return true if equal, otherwise false
     */
    public static boolean compareFlatElements(Element a, Element b) {
        if ((a == null) || (b == null)) return false;
        if (!a.getLocalName().equals(b.getLocalName())) return false;

        for (int i=0; i < a.getAttributeCount(); ++i) {
            Attribute aAtt = a.getAttribute(i);
            Attribute bAtt = b.getAttribute(aAtt.getLocalName());
            if (bAtt == null) return false;
            if (!aAtt.getValue().equals(bAtt.getValue())) return false;
        }
        return true;
    }

    /**
     * this method adds element addThis to a timely sequenced list, the map, and ensures the timely order of the elements in the map;
     * therefore, addThis must contain the attribute "date"; if not, addThis is appended at the end
     * @param addThis an xml element (should have an attribute date)
     * @param map a timely sequenced list of elements with attribute date
     * @return index of the element in the map or -1 if insertion failed
     */
    public static int addToMap(Element addThis, Element map) {
        if ((map == null) || (addThis == null))                                     // no map or no element to insert
            return -1;                                                              // no insertion

        if (addThis.getAttribute("date") == null) {                                 // no attribute date
            map.appendChild(addThis);                                               // simply append addThis to the end of the map
            return map.getChildCount()-1;                                           // and return the index
        }

        Nodes es = map.query("descendant::*[attribute::date]");                     // get all elements in the map that have an attribute date
        if (es.size() == 0) {                                                       // if there are no elements in the map with a date attribute
            map.appendChild(addThis);                                               // simply append addThis to the end of the map
            return map.getChildCount()-1;                                           // and return the index
        }

        double date = Double.parseDouble(addThis.getAttributeValue("date"));        // get the date of addThis
        for (int i = es.size()-1; i >= 0; --i) {                                    // go through the elements
            if (Double.parseDouble(((Element)es.get(i)).getAttributeValue("date")) <= date) {  // if the element directly before date is found
                int index = map.indexOf(es.get(i));                                 // get the index of the element just found
                map.insertChild(addThis, ++index);                                  // insert addThis right after the element
                return index;                                                       // return the index
            }
        }

        // if all elements in the map had a date later than addThis's date
        map.insertChild(addThis, 0);                                                // insert addThis at the front of the map (as first child)
        return 0;                                                                   // return the index
    }

    /**
     * this method parses an input string, extracts all integer substrings and returns them as a list of integers
     * @param string string to parse
     * @return integers found in the string, in order
     */
    public static ArrayList<Integer> extractAllIntegersFromString(String string) {
        string.replaceAll(" bis ", " -");
        string.replaceAll(" to ", " -");
        Pattern p = Pattern.compile("-?\\d+");
        Matcher m = p.matcher(string);

        ArrayList<Integer> results = new ArrayList<>();
        while (m.find()) {
            results.add(Integer.parseInt(m.group()));
        }
        return results;                                         // return the resulting list of integers
    }

    /**
     * create a flat copy of element e including its attributes but not its child elements
     * @param e source XML element
     * @return cloned element and its attributes, or null if the source is null
     */
    public static Element cloneElement(Element e) {
        if (e == null) return null;

        Element clone = new Element(e.getLocalName());
        clone.setNamespaceURI(e.getNamespaceURI());
        for (int i = e.getAttributeCount()-1; i >= 0; --i) {
            Attribute att = new Attribute(e.getAttribute(i).getLocalName(), e.getAttribute(i).getValue());
            if(att.getLocalName().equals("id"))
                att.setNamespace("xml", "http://www.w3.org/XML/1998/namespace");
            clone.addAttribute(att);
        }

        return clone;
    }

    /**
     * returns the attribute with the specified name contained in ofThis, or null if that attribute does not exist, namespace is ignored
     * @param name name of the XML attribute
     * @param ofThis XML element to inspect
     * @return matching attribute, or null if there is none
     */
    public static Attribute getAttribute(String name, Element ofThis) {
        if (ofThis == null) return null;

        Attribute a = ofThis.getAttribute(name);
        if (a != null) return a;

        a = ofThis.getAttribute(name, ofThis.getNamespaceURI());
        if (a != null) return a;

        a = ofThis.getAttribute(name, "http://www.w3.org/XML/1998/namespace");
        if (a != null) return a;

        return null;
    }

    /**
     * returns the value of attribute name in Element ofThis as String, or empty string if attribute does not exist, namespace is ignored
     * @param name name of the XML attribute
     * @param ofThis XML element to inspect
     * @return attribute value, or an empty string if it is missing
     */
    public static String getAttributeValue(String name, Element ofThis) {
        Attribute a = getAttribute(name, ofThis);
        if (a == null) return "";
        return a.getValue();
    }

    /**
     * removes all attributes fromThis element, but keeps the attributes listed in exceptThese
     * @param fromThis source element
     * @param exceptThese e.g. Arrays.asList("accid", "pname", "oct", "dur", "id")
     */
    public static void removeAllAttributes(Element fromThis, List<String> exceptThese) {
        for(int i = 0; i < fromThis.getAttributeCount();) {
            Attribute attr = fromThis.getAttribute(i);
            if(exceptThese.contains(attr.getLocalName())) {
                i++;
                continue;
            }
            fromThis.removeAttribute(attr);
        }
    }

    /**
     * creates an Element with localName and UUID
     * @param localName local name of the XML element
     * @return new element with a generated ID
     */
    public static Element createElement(String localName) {
        return Helper.createElement(localName, false);
    }
    /**
     * creates an Element with localName and UUID
     * @param localName MEI name
     * @param shortUUID indicates to give a short UUID or not
     * @return new element with a generated ID
     */
    public static Element createElement(String localName, boolean shortUUID) {
        Element e = new Element(localName);
        Helper.addUUID(e, shortUUID);
        return e;
    }

    /**
     * appends child directly after sibling to sibling's parent
     * @param child child XML element
     * @param sibling sibling XML element
     */
    public static void appendChildAfterSibling(Element child, Element sibling) {
        Element parent = Helper.getParentElement(sibling);
        int index = parent.indexOf(sibling) + 1;
        parent.insertChild(child, index);
    }

    /**
     * Add a UUID-based xml:id to the specified element.
     * Caution: If the element has already an xml:id, it will be overwritten!
     * @param toThis destination XML element
     * @return UUID assigned to the element
     */
    public static String addUUID(Element toThis) {
        return addUUID(toThis, false, true);
    }
    /**
     * Add a UUID-based xml:id to the specified element.
     * Caution: If the element has already an xml:id, it will be overwritten!
     * @param toThis destination XML element
     * @param shortVersion cuts the UUID to a shorter version, that might not be unique anymore
     * @return UUID assigned to the element
     */
    public static String addUUID(Element toThis, boolean shortVersion) {
        return addUUID(toThis, shortVersion, true);
    }
    /**
     * Add a UUID-based xml:id to the specified element.
     * Caution: If the element has already an xml:id, it will be overwritten!
     * @param toThis destination XML element
     * @param shortVersion cuts the UUID to a shorter version, that might not be unique anymore
     * @param addNamespace adds xml as namespace (this is for MEI not MSM)
     * @return UUID assigned to the element
     */
    public static String addUUID(Element toThis, boolean shortVersion, boolean addNamespace) {
        String uuid = "meico_" + UUID.randomUUID().toString();             // generate new id
        if (shortVersion) {
            String[] splitted = uuid.split("-", 2);
            if (splitted.length > 0)
                uuid = splitted[0];
        }
        Attribute a = new Attribute("id", uuid);                            // create an attribute
        if(addNamespace)
            a.setNamespace("xml", "http://www.w3.org/XML/1998/namespace");      // set its namespace to xml
        if(toThis != null)
            toThis.addAttribute(a);                                             // add attribute to the element
        return uuid;
    }

    /**
     * copies the id attribute ofThis into toThis
     * @param ofThis XML element to inspect
     * @param toThis destination XML element
     * @return newly created attribute
     */
    public static Attribute copyId(Element ofThis, Element toThis) {
//        return copyIdNoNs(ofThis, toThis);
        return copyIdNs(ofThis, toThis);
    }

    /**
     * copies the id attribute from ofThis (if present) into toThis, without namespace binding
     * @param ofThis XML element to inspect
     * @param toThis destination XML element
     * @return newly created attribute
     */
    public static Attribute copyIdNoNs(Element ofThis, Element toThis) {
        Attribute id = Helper.getAttribute("id", ofThis);
        if (id != null) {
            Attribute newId = new Attribute("id", id.getValue());
            toThis.addAttribute(newId);
            return newId;
        }
        return null;
    }

    /**
     * copies the id attribute from ofThis (if present) into toThis, retaining its namespace
     * @param ofThis XML element to inspect
     * @param toThis destination XML element
     * @return newly created attribute
     */
    private static Attribute copyIdNs(Element ofThis, Element toThis) {
        Attribute id = Helper.getAttribute("id", ofThis);
        if (id != null) {
            Attribute newId = id.copy();
            toThis.addAttribute(newId);
            return newId;
        }
        return null;
    }

    /**
     * returns the parent element of ofThis as element or null
     * @param ofThis XML element to inspect
     * @return parent element, or null if there is no element parent
     */
    public static Element getParentElement(Element ofThis) {
        if (ofThis == null)
            return null;
        for (Node e = ofThis.getParent(); e != null; e = e.getParent()) {
            if (e instanceof Element) return (Element)e;
        }
        return null;
    }

    /**
     * determines if the child is in the subtree of parent
     * @param child child XML element
     * @param parent parent XML element
     * @return true if the element is a child of the given parent
     */
    public static boolean isChildOf(Element child, Element parent) {
        if ((child == null) || (parent == null))
            return false;
        for (Element par = Helper.getParentElement(child); par != null; par = Helper.getParentElement(par)) {
            if (par == parent)
                return true;
        }
        return false;
    }

    /**
     * Returns the closest element of a certain name along the parent tree.
     * ofThis is not checked for name, since it cannot be a predecessor of itself.
     * @param name local name to match among ancestors
     * @param ofThis XML element to inspect
     * @return nearest ancestor with the given name, or null if none matches
     */
    public static Element getClosestParent(String name, Element ofThis){
        for (Element parent = Helper.getParentElement(ofThis); parent != null; parent = Helper.getParentElement(parent)) {
            if(parent.getLocalName().equals(name))
                return parent;
        }
        return null;
    }

    /**
     * Returns the closest element that contains a certain attribute name along the parent tree.
     * ofThis is not checked for the attribute, since it cannot be a predecessor of itself.
     * @param attrName name of the XML attribute
     * @param ofThis XML element to inspect
     * @return nearest ancestor with the specified attribute, or null if none matches
     */
    public static Element getClosestParentByAttribute(String attrName, Element ofThis){
        Element parent = Helper.getParentElement(ofThis);
        while(parent != null && !parent.equals(ofThis.getDocument().getRootElement())){
            String attr = Helper.getAttributeValue(attrName, parent);
            if(attr != null && !attr.isEmpty())
                return parent;
            parent = Helper.getParentElement(parent);
        }
        return null;
    }

    /**
     * When articulationMaps are expanded via GenericMap.applySequencingMap() the noteid attribute is not updated.
     * Therefor, we get a HashMap from Msm.resolveRepetitions() and apply it to the already expanded articulationMap via this method.
     * It is used in classes meico.app.gui.DataObject and meico.app.Main. At the moment of invoking this method the maps have been expanded and only the noteids need to be updated.
     * @param map map to read or update
     * @param noteIdMappings mapping between original and expanded note IDs
     */
    public static void updateMpmNoteidsAfterResolvingRepetitions(GenericMap map, HashMap<String, String> noteIdMappings) {
        for (Map.Entry<String, String> mapping : noteIdMappings.entrySet()) {                                   // for all mappings
            Nodes ns = map.getXml().query("descendant::*[attribute::noteid = '#" + mapping.getKey() + "']");    // get all elements with the noteid attribute and the specific value
            if (ns.size() < 2)                                                                                  // if there is none or only one
                continue;                                                                                       // no need to change that value, the first one keeps the original

            String current = mapping.getKey();                                          // this string will be set to the subsequent values: "originalID" -> "meico_repetition_1_originalID" -> "meico_repetition_2_originalID" -> and so on
//            System.out.println(ns.get(0).toXML());
            for (int i = 1; i < ns.size(); ++i) {                                       // iterate through the elements that refer to this noteid starting with the second (the first one keeps its original value)
                current = noteIdMappings.get(current);                                  // get the next value
                Attribute a = Helper.getAttribute("noteid", ((Element) ns.get(i)));     // get the attribute
                a.setValue("#" + current);                                              // set the attribute value
//                System.out.println(ns.get(i).toXML());
            }
//            System.out.println("");
        }
    }

    /**
     * convert the MEI duration string into decimal (e.g., 4 -&gt; 1/4) and returns the result
     * @param durString notated duration value
     * @return duration as a fraction of a whole note, or zero if unrecognized
     */
    public static double meiDuration2decimal(String durString) {
        switch (durString) {
            case "maxima":return 8.0;
            case "long":  return 4.0;
            case "breve": return 2.0;
            case "1":     return 1.0;
            case "2":     return 0.5;
            case "4":     return 0.25;
            case "8":     return 0.125;
            case "16":    return 0.0625;
            case "32":    return 0.03125;
            case "64":    return 0.015625;
            case "128":   return 0.0078125;
            case "256":   return 0.00390625;
            case "512":   return 0.001953125;
            case "1024":  return 0.0009765625;
            case "2048":  return 0.00048828125;
        }
        return 0.0;
    }

    /**
     * convert MEI duration to MusicXML duration
     * @param durString notated duration value
     * @return MusicXML duration name, or the input if not mapped
     */
    public static String meiDuration2MusicxmlDuration(String durString) {
        switch (durString) {
            case "maxima":
            case "long":
            case "breve": return durString;
            case "1":     return "whole";
            case "2":     return "half";
            case "4":     return "quarter";
            case "8":     return "eighth";
            case "16":    return durString + "th";
            case "32":    return durString + "nd";
            case "64":
            case "128":
            case "256":   return durString + "th";
            case "512":   return durString + "nd";
            case "1024":
            case "2048":  return durString + "th";
        }
        return durString;
    }

    /**
     * convert a duration specified in pulses (based on ppq) to decimal format
     * @param pulses position in MIDI ticks
     * @param ppq timing resolution in pulses per quarter note
     * @return duration as a fraction of a whole note
     */
    public static double pulseDuration2decimal(double pulses, int ppq) {
        return pulses / (ppq * 4.0);
    }

    /**
     * generate an HTML Unicode string with the note/rest value and dots according to the specified duration
     * @param duration note or event duration
     * @param isRest whether the event is a rest
     * @return note or rest symbol as an HTML character reference
     */
    public static String decimalDuration2HtmlUnicode(double duration, boolean isRest) {
        if (duration < 0.0078125)
            return isRest ? "rest" : "note";
        if (duration < 0.015625)
            return (isRest ? "&#119106;" : "&#119140;") + durationRemainder2UnicodeDots(0.0078125, duration - 0.0078125);
        if (duration < 0.03125)
            return (isRest ? "&#119105;" : "&#119139;") + durationRemainder2UnicodeDots(0.015625, duration - 0.015625);
        if (duration < 0.0625)
            return (isRest ? "&#119104;" : "&#119138;") + durationRemainder2UnicodeDots(0.03125, duration - 0.03125);
        if (duration < 0.125)
            return (isRest ? "&#119103;" : "&#119137;") + durationRemainder2UnicodeDots(0.0625, duration - 0.0625);
        if (duration < 0.25)
            return (isRest ? "&#119102;" : "&#119136;") + durationRemainder2UnicodeDots(0.125, duration - 0.125);
        if (duration < 0.5)
            return (isRest ? "&#119101;" : "&#119135;") + durationRemainder2UnicodeDots(0.25, duration - 0.25);
        if (duration < 1.0)
            return (isRest ? "&#119100;" : "&#119134;") + durationRemainder2UnicodeDots(0.5, duration - 0.5);
        if (duration < 2.0)
            return (isRest ? "&#119099;" : "&#119133;") + durationRemainder2UnicodeDots(1.0, duration - 1.0);
        if (duration < 4.0)
            return (isRest ? "2 &#119098;" : "&#119132;") + durationRemainder2UnicodeDots(2.0, duration - 2.0);
        if (duration < 8.0)
            return (isRest ? "4 &#119098;" : "&#119223;") + durationRemainder2UnicodeDots(4.0, duration - 4.0);
        if (duration == 8.0)
            return (isRest ? "8 &#119098;" : "&#119222;");
        else
            return isRest ? "rest" : "note";
    }

    /**
     * generate an HTML Unicode string with the note/rest value and dots according to the specified duration
     * @param duration note or event duration
     * @param isRest whether the event is a rest
     * @return note or rest symbol as a UTF-16 string
     */
    public static String decimalDuration2Utf16SurrogatePair(double duration, boolean isRest) {
        if (duration < 0.0078125)
            return isRest ? "rest" : "note";
        if (duration < 0.015625)
            return (isRest ? "\uD834\uDD42" : "\uD834\uDD64") + durationRemainder2UnicodeDots(0.0078125, duration - 0.0078125);
        if (duration < 0.03125)
            return (isRest ? "\uD834\uDD41" : "\uD834\uDD63") + durationRemainder2UnicodeDots(0.015625, duration - 0.015625);
        if (duration < 0.0625)
            return (isRest ? "\uD834\uDD40" : "\uD834\uDD62") + durationRemainder2UnicodeDots(0.03125, duration - 0.03125);
        if (duration < 0.125)
            return (isRest ? "\uD834\uDD3F" : "\uD834\uDD61") + durationRemainder2UnicodeDots(0.0625, duration - 0.0625);
        if (duration < 0.25)
            return (isRest ? "\uD834\uDD3E" : "\uD834\uDD60") + durationRemainder2UnicodeDots(0.125, duration - 0.125);
        if (duration < 0.5)
            return (isRest ? "\uD834\uDD3D" : "\uD834\uDD5F") + durationRemainder2UnicodeDots(0.25, duration - 0.25);
        if (duration < 1.0)
            return (isRest ? "\uD834\uDD3C" : "\uD834\uDD5E") + durationRemainder2UnicodeDots(0.5, duration - 0.5);
        if (duration < 2.0)
            return (isRest ? "\uD834\uDD3B" : "\uD834\uDD5D") + durationRemainder2UnicodeDots(1.0, duration - 1.0);
        if (duration < 4.0)
            return (isRest ? "2 \uD834\uDD3A" : "\uD834\uDD5C") + durationRemainder2UnicodeDots(2.0, duration - 2.0);
        if (duration < 8.0)
            return (isRest ? "4 \uD834\uDD3A" : "\uD834\uDDB7") + durationRemainder2UnicodeDots(4.0, duration - 4.0);
        if (duration == 8.0)
            return (isRest ? "8 \uD834\uDD3A" : "\uD834\uDDB6");
        else
            return isRest ? "rest" : "note";
    }


    /**
     * This is a helper method for decimalDuration2HtmlUnicode().
     * From a decimal duration value, take the undotted note value and the remainder. This method computes the number of dots and
     * @param undottedNoteValue note duration before applying dots
     * @param remainder unused portion of the duration
     * @return Unicode augmentation dots for the remaining duration
     */
    private static String durationRemainder2UnicodeDots(double undottedNoteValue, double remainder) {
        String dots = "";
        double v = undottedNoteValue / 2.0;
        for (double r = remainder; (r >= v) && (r >= 0.0078125); v /= 2.0) {
            dots = dots.concat(".");
            r -= v;
        }
        return dots;
    }

    /**
     * compute the decimal value of the accidental (1 = 1 semitone)
     * @param accid string to be converted
     * @return decimal value of the accidental
     */
    public static double accidString2decimal(String accid) {
        double accidentals = 0.0;
        switch (accid) {
            case "s":    accidentals = 1;    break;
            case "f":    accidentals = -1;   break;
            case "ss":   accidentals = 2;    break;
            case "x":    accidentals = 2;    break;
            case "ff":   accidentals = -2;   break;
            case "xs":   accidentals = 3;    break;
            case "ts":   accidentals = 3;    break;
            case "tf":   accidentals = -3;   break;
            case "n":    break;
            case "nf":   accidentals = -1;   break;
            case "ns":   accidentals = 1;    break;
            case "su":   accidentals = 1.5;  break;
            case "sd":   accidentals = 0.5;  break;
            case "fu":   accidentals = -0.5; break;
            case "fd":   accidentals = -1.5; break;
            case "nu":   accidentals = 0.5;  break;
            case "nd":   accidentals = -0.5; break;
            case "1qf":  accidentals = -0.5; break;
            case "3qf":  accidentals = -1.5; break;
            case "1qs":  accidentals = 0.5;  break;
            case "3qs":  accidentals = 1.5;  break;
        }
        return accidentals;
    }

    /**
     * Convert a decimal accidental to an MEI accidental string
     * @param accid accidental
     * @return MEI accidental for the given semitone offset, or an empty string if unsupported
     */
    public static String accidDecimal2String(double accid) {
        if (accid == 1.0)
            return "s";
        if (accid == -1.0)
            return "f";
        if (accid == 2.0)
            return "ss";
        if (accid == -2.0)
            return "ff";
        if (accid == 3.0)
            return "xs";
        if (accid == -3.0)
            return "tf";
        if (accid == 0.0)
            return "n";
        if (accid == -0.5)
            return "1qf";
        if (accid == -1.5)
            return "3qf";
        if (accid == 0.5)
            return "1qs";
        if (accid == 1.5)
            return "3qs";
        return "";
    }

    /**
     * convert an MEI accid string to a MusicXML accid string
     * @param accid accidental
     * @return corresponding MusicXML accidental
     */
    public static String meiAccid2MusicxmlAccid(String accid){
        String accidental = "";
        switch (accid) {
            case "s":    accidental = "sharp";    break;
            case "f":    accidental = "flat";   break;
            case "ss":   accidental = "sharp-sharp";    break;
            case "x":    accidental = "double-sharp";    break;
            case "ff":   accidental = "flat-flat";   break;
            case "xs":
            case "ts":   accidental = "triple-sharp";    break;
            case "tf":   accidental = "triple-flat";   break;
            case "n":    accidental = "natural"; break;
            case "nf":   accidental = "natural-flat";   break;
            case "ns":   accidental = "natural-sharp";    break;
            case "su":   accidental = "sharp-up";  break;
            case "sd":   accidental = "sharp-down";  break;
            case "fu":   accidental = "flat-up"; break;
            case "fd":   accidental = "flat-down"; break;
            case "nu":   accidental = "natural-up";  break;
            case "nd":   accidental = "natural-down"; break;
            case "1qf":  accidental = "quarter-flat"; break;
            case "3qf":  accidental = "three-quarters-flat"; break;
            case "1qs":  accidental = "quarter-sharp";  break;
            case "3qs":  accidental = "three-quarters-sharp";  break;
        }
        return accidental;
    }

    /**
     * compute the string value of accidental decimal value (1 = 1 semitone)
     * @param accid double value of accidental
     * @return string value of the accidental
     */
    public static String accidDecimal2unicodeString(double accid) {
        if (accid == 0.0) {
            return "";
        } else if (accid == 1.0) {
            return "&#9839;";
        } else if (accid == -1.0) {
            return "&#9837;";
        } else if (accid == 2.0) {
            return "&#119082;";
        } else if (accid == -2.0) {
            return "&#119083;";
        } else if (accid == 3.0) {
            return "&#119082;&#9839;";
        } else if (accid == -3.0) {
            return "&#9837;&#9837;&#9837;";
        } else if (accid == 1.5) {
            return "&#119088;";
        } else if (accid == 0.5) {
            return "&#119090;";
        } else if (accid == -0.5) {
            return "&#119091;";
        } else if (accid == -1.5) {
            return "&#119085;";
        }
        return "?";
    }

    /**
     * Shifts MEI note diatonically by a given number of steps.
     * Updates both the pitch name ("pname") and the octave ("oct") of the note element accordingly.
     *
     * @param note MEI note
     * @param steps Number of steps that are shifted. 0 is no shift (unison) and thereby 7 is shifting an octave.
     */
    public static void shiftNoteDiatonicly(Element note, int steps) {
        Attribute pname = note.getAttribute("pname");
        if(pname == null)
            return;

        List<String> names = Arrays.asList( "c", "d", "e", "f", "g", "a", "b" );
        String noteName = pname.getValue().toLowerCase();
        int index = names.indexOf(noteName);
        int shift = (index + steps);
        int shiftedOctaves = (int) Math.floor((float)shift / 7.0F);     // floor down as the "0"-octave is [0..6]
        int oct = Integer.parseInt(note.getAttributeValue("oct"));
        note.addAttribute(new Attribute("oct", String.valueOf(oct + shiftedOctaves)));

        int shiftedIndex = shift % names.size();
        if (shiftedIndex < 0)                                   // modulo could be negativ
            shiftedIndex += names.size();
        String shiftedNoteName = names.get(shiftedIndex);
        note.addAttribute(new Attribute("pname", shiftedNoteName));
    }

    /**
     * returns halfsteps according to c (from c to pname)
     * @param pname notated pitch name
     * @return number of semitones above C for the pitch name
     */
    public static int getHalfstepsFromC(String pname) {
        switch(pname.toLowerCase()) {
            case "c": return 0;
            case "d": return 2;
            case "e": return 4;
            case "f": return 5;
            case "g": return 7;
            case "a": return 9;
            case "b": return 11;
            default:  return 0;
        }
    }

    /**
     * returns halfsteps between pname1 and pname2 (always positive)
     * @param pname1 first pitch name
     * @param pname2 second pitch name
     * @return semitone difference (always positive, within an octave)
     */
    public static int getHalfstepsBetween(String pname1, String pname2) {
        return Math.abs(getHalfstepsFromC(pname2) - getHalfstepsFromC(pname1));
    }

    /**
     * converts an mei pname to a midi pitch number in the first midi octave
     * @param pname pname string
     * @return midi pitch number in the first midi octave (one octave below the first MEI CMN octave)
     */
    public static double pname2midi(String pname) {
        switch (pname) {      // get value of attribute (first character of the array, it hopefully has only one character!)
            case "b#":
            case "B#":
            case "bs":
            case "Bs":
            case "c":
            case "C":  return 0.0;
            case "c#":
            case "C#":
            case "cs":
            case "Cs":
            case "db":
            case "Db":
            case "df":
            case "Df": return 1.0;
            case "d":
            case "D":  return 2.0;
            case "d#":
            case "D#":
            case "ds":
            case "Ds":
            case "eb":
            case "Eb":
            case "ef":
            case "Ef": return 3.0;
            case "fb":
            case "Fb":
            case "ff":
            case "Ff":
            case "e":
            case "E":  return 4.0;
            case "e#":
            case "E#":
            case "es":
            case "Es":
            case "f":
            case "F":  return 5.0;
            case "f#":
            case "F#":
            case "fs":
            case "Fs":
            case "gb":
            case "Gb":
            case "gf":
            case "Gf": return 6.0;
            case "g":
            case "G":  return 7.0;
            case "g#":
            case "G#":
            case "gs":
            case "Gs":
            case "ab":
            case "Ab":
            case "af":
            case "Af": return 8.0;
            case "a":
            case "A":  return 9.0;
            case "cb":
            case "Cb":
            case "cf":
            case "Cf":
            case "b":
            case "B":  return 11.0;
            default:   return -1.0;
        }
    }

    /**
     * converts a midi pitch value to a pitch name string (which inclused enharmonic equivalents)
     * @param midipitch midi pitch value
     * @return pitch name string
     */
    public static String midi2pname(double midipitch) {
        int pitchclass = (int)Math.round(midipitch % 12.0);
        switch (pitchclass) {
            case 0:  return "C";
            case 1:  return "C# Db";    // Never change these enharmonic writings, method midiPitch2Mei() relys on this!
            case 2:  return "D";
            case 3:  return "D# Eb";
            case 4:  return "E";
            case 5:  return "F";
            case 6:  return "F# Gb";
            case 7:  return "G";
            case 8:  return "G# Ab";
            case 9:  return "A";
            case 10: return "A# Bb";
            case 11: return "B";
            default: return "";
        }
    }

    /**
     * convert a midi pitch value to a pitch name string witout accidental, the accidental will be ecoded in a separate string;
     * this method is used during MIDI to MSM conversion in class meico.midi.Midi2MSMConverter
     * @param useSharpInsteadOfFlat use sharp or flat for accidental?
     * @param midipitch midi pitch value
     * @param pnameAccid output pitch name without accidental, the output accidental string (MSM style)
     */
    public static void midi2PnameAndAccid(boolean useSharpInsteadOfFlat, double midipitch, String[] pnameAccid) {
        if (pnameAccid.length < 2) {
            System.err.println("Error in method meico.mei.Helper.midi2PnameAndAccid: Array length of pnameAccid should be at least 2.");
            return;
        }

        int pitchclass = (int)Math.round(midipitch % 12.0);
        switch (pitchclass) {
            case 0:
                pnameAccid[0] = "C";
                pnameAccid[1] = "0.0";
                return;
            case 1:
                if (useSharpInsteadOfFlat) {
                    pnameAccid[0] = "C";
                    pnameAccid[1] = "1.0";
                }
                else {
                    pnameAccid[0] = "D";
                    pnameAccid[1] = "-1.0";
                }
                return;
            case 2:
                pnameAccid[0] = "D";
                pnameAccid[1] = "0.0";
                return;
            case 3:
                if (useSharpInsteadOfFlat) {
                    pnameAccid[0] = "D";
                    pnameAccid[1] = "1.0";
                }
                else {
                    pnameAccid[0] = "E";
                    pnameAccid[1] = "-1.0";
                }
                return;
            case 4:
                pnameAccid[0] = "E";
                pnameAccid[1] = "0.0";
                return;
            case 5:
                pnameAccid[0] = "F";
                pnameAccid[1] = "0.0";
                return;
            case 6:
                if (useSharpInsteadOfFlat) {
                    pnameAccid[0] = "F";
                    pnameAccid[1] = "1.0";
                }
                else {
                    pnameAccid[0] = "G";
                    pnameAccid[1] = "-1.0";
                }
                return;
            case 7:
                pnameAccid[0] = "G";
                pnameAccid[1] = "0.0";
                return;
            case 8:
                if (useSharpInsteadOfFlat) {
                    pnameAccid[0] = "G";
                    pnameAccid[1] = "1.0";
                }
                else {
                    pnameAccid[0] = "A";
                    pnameAccid[1] = "-1.0";
                }
                return;
            case 9:
                pnameAccid[0] = "A";
                pnameAccid[1] = "0.0";
                return;
            case 10:
                if (useSharpInsteadOfFlat) {
                    pnameAccid[0] = "A";
                    pnameAccid[1] = "1.0";
                }
                else {
                    pnameAccid[0] = "B";
                    pnameAccid[1] = "-1.0";
                }
                return;
            case 11:
                pnameAccid[0] = "B";
                pnameAccid[1] = "0.0";
                return;
            default:
                pnameAccid[0] = "";
                pnameAccid[1] = "";
        }
    }

    /**
     * Map midi pitch to octave.
     * @param midiPitch MIDI note number
     * @return octave number of the MIDI pitch
     */
    public static int midi2Octave(double midiPitch){
        return (int) Math.floor(midiPitch / 12.0) - 1;
    }

    /**
     * convert MIDI pitch number to MEI strings
     * @param midiPitch MIDI note number
     * @param useSharpInsteadOfFlat whether to prefer sharp spellings over flats
     * @return a String array with [pname, accidental, octave]
     */
    public static String[] midiPitch2Mei(double midiPitch, boolean useSharpInsteadOfFlat) {
        String pnameWithAcc = Helper.midi2pname(midiPitch);

        // pname and accidental
        String pname;
        String acc = "";
        if (pnameWithAcc.length() < 2)
            pname = pnameWithAcc;
        else {                                              // if the string is longer than 1 character, it contains a # for the first and a b for the enharmonic second in pname
            if (useSharpInsteadOfFlat) {                    // use the first version
                pname = pnameWithAcc.substring(0, 1);
                acc = "s";
            } else {                                        // use the enharmonic counterpart
                pname = pnameWithAcc.substring(3, 4);
                acc = "f";
            }
        }
        pname = pname.toLowerCase();

        // octave
        String oct = Integer.toString(Helper.midi2Octave(midiPitch));

        return new String[]{pname, acc, oct};
    }

    /**
     * just a little helper method to separate the filename from the extension
     * @param filename filename string incl. extension (may include the complete path)
     * @return filename/path without extension
     */
    public static String getFilenameWithoutExtension(String filename){
        int i = filename.lastIndexOf('.');

        if (i == 0)
            return filename;

        return filename.substring(0, i);
    }

    /**
     * writes the mup document to a file (filename should include the path and the extension .mup)
     *
     * @param filename filename string; it should include the path and the extension .mup
     * @param string text to write.
     * @return true if success, false if an error occured
     */
    public static boolean writeStringToFile(String string, String filename) {
        if (string == null) {
            System.err.println("String undefined!");
            return false;
        }

        if (filename == null) {
            System.err.println("Filename undefined!");
            return false;
        }

        // create the file in the file system
        File file = new File(filename);
        file.getParentFile().mkdirs();                              // ensure that the directory exists
        try {
            file.createNewFile();                                   // create the file if it does not already exist
        } catch (IOException | SecurityException e) {
            e.printStackTrace();
            return false;
        }

        try( PrintWriter out = new PrintWriter(filename)  ){
            out.println(string);
            return true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * a helper method to perform XSL transforms
     * @param input in input xml document
     * @param xslt XSLT stylesheet
     * @return output Document of the transform or null if output not contains a single root or stylesheet error occurs
     */
    public synchronized static Document xslTransformToDocument(Document input, File xslt) {
        String xml = Helper.xslTransformToString(input.toXML(), xslt);
        assert xml != null;

        Builder builder = new Builder(false);   // we leave the validate argument false
        try {
            return builder.build(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (ParsingException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * a helper method to perform XSL transforms
     * @param input in input xml document
     * @param transformer XSLT stylesheet
     * @return output Document of the transform or null if output not contains a single root or stylesheet error occurs
     */
    public synchronized static Document xslTransformToDocument(Document input, Xslt30Transformer transformer) {
        String xml = Helper.xslTransformToString(input.toXML(), transformer);
        assert xml != null;

        Builder builder = new Builder(false);   // we leave the validate argument false
        try {
            return builder.build(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (ParsingException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * a helper method to perform XSL transforms
     * @param input in input xml document
     * @param xslt XSLT stylesheet
     * @return output string (null in case of an error)
     */
    public synchronized static String xslTransformToString(Document input, File xslt) {
        return Helper.xslTransformToString(input.toXML(), xslt);
    }

    /**
     * a helper method to perform XSL transforms
     * @param input in input xml document
     * @param transformer XSLT stylesheet
     * @return output string (null in case of an error)
     */
    public synchronized static String xslTransformToString(Document input, Xslt30Transformer transformer) {
        return Helper.xslTransformToString(input.toXML(), transformer);
    }

    /**
     * Applies the stylesheet to XML text and returns the transformed text.
     * @param input XML text to transform.
     * @param transformer XSLT transformer to apply.
     * @return transformed XML text, or null if the transformation fails.
     */
    public synchronized static String xslTransformToString(String input, Xslt30Transformer transformer) {
        StreamSource source = new StreamSource(new StringReader(input));    // get the input string in a StreamSource
        StringWriter output = new StringWriter();                           // the output goes into a StringWriter
        Processor processor = new Processor(false);                         // we need a Processor
        Serializer destination = processor.newSerializer(output);           // the transformer need an instance of Destination to output, here we use a Serializer as destination and it outputs into the StringWriter
        try {
            transformer.applyTemplates(source, destination);                // do the transform
        } catch (SaxonApiException e) {
            e.printStackTrace();
            return null;
        }
        return output.toString();                                           // return the buffer of the StringWriter as String
    }

    /**
     * a helper method to perform XSL transforms
     * https://www.saxonica.com/html/documentation/using-xsl/embedding/s9api-transformation.html
     * @param input input to convert
     * @param xslt file containing the XSL stylesheet
     * @return transformed XML as a string, or null if the transformation fails
     */
    public synchronized static String xslTransformToString(String input, File xslt) {
        StreamSource source = new StreamSource(new StringReader(input));    // get the input string in a StreamSource
        StringWriter output = new StringWriter();                           // the output goes into a StringWriter
        Processor processor = new Processor(false);                         // we need a Processor
        Serializer destination = processor.newSerializer(output);           // the transformer need an instance of Destination to output, here we use a Serializer as destination and it outputs into the StringWriter

        // do the transform with XSLT 1.0 and 2.0 transformer
//        try {
//            XsltTransformer transformer = Helper.makeXsltTransformer(xslt, processor, source, destination);                    // from the executable get the transformer
//            transformer.transform();
//        } catch (SaxonApiException | FileNotFoundException e) {
//            e.printStackTrace();
//            return null;
//        }
//        return output.toString();

        Xslt30Transformer transformer30;
        try {
            transformer30 = Helper.makeXslt30Transformer(xslt);  // make a transformer
            transformer30.applyTemplates(source, destination);              // do the transform
        } catch (SaxonApiException | FileNotFoundException e) {
            e.printStackTrace();
            return null;
        }
        return output.toString();                                           // return the buffer of the StringWriter as String
    }

    /**
     * compile an XSLT 1.0 or 2.0 compatible Transformer from a given xslt stylesheet using the given processor and set the source and destination
     * @param xslt file containing the XSL stylesheet
     * @param processor Saxon processor used to compile the stylesheet
     * @param source source input
     * @param destination destination that receives the result
     * @return transformer configured with the source and destination
     * @throws SaxonApiException if the stylesheet cannot be compiled
     * @throws FileNotFoundException if the stylesheet cannot be opened
     */
    public synchronized static XsltTransformer makeXsltTransformer(File xslt, Processor processor, Source source, Destination destination) throws SaxonApiException, FileNotFoundException {
        // get XSLT stylesheet as (Stream)Source object
        FileReader fileReader;
        fileReader = new FileReader(xslt);
        Source streamSource = new StreamSource(fileReader);

        // create the transformer
//        Processor processor = new Processor(false);                         // we need a Processor
        XsltCompiler compiler = processor.newXsltCompiler();                // from it create a compiler that compiles the stylesheet to an executable
        XsltExecutable executable;
        executable = compiler.compile(streamSource);                        // compile the stylesheet and get the executable
        XsltTransformer transformer = executable.load();                    // from the executable get the transformer
        transformer.setDestination(destination);
        transformer.setSource(source);

        return transformer;
    }

    /**
     * compile an XSLT 3.0 Transformer from a given xslt stylesheet using the given Processor instance
     * @param xslt file containing the XSL stylesheet
     * @param processor Saxon processor used to compile the stylesheet
     * @return compiled XSLT 3.0 transformer
     * @throws SaxonApiException if the stylesheet cannot be compiled
     * @throws FileNotFoundException if the stylesheet cannot be opened
     */
    public synchronized static Xslt30Transformer makeXslt30Transformer(File xslt, Processor processor) throws SaxonApiException, FileNotFoundException {
        // get XSLT stylesheet as (Stream)Source object
        FileReader fileReader;
        fileReader = new FileReader(xslt);
        Source streamSource = new StreamSource(fileReader);

        // create the transformer
//        Processor processor = new Processor(false);                         // we need a Processor
        XsltCompiler compiler = processor.newXsltCompiler();                // from it create a compiler that compiles the stylesheet to an executable
        XsltExecutable executable;
        executable = compiler.compile(streamSource);                        // compile the stylesheet and get the executable

        return executable.load30();                                         // from the executable get the transformer
    }

    /**
     * compile an XSLT 3.0 Transformer from a given xslt stylesheet
     * @param xslt file containing the XSL stylesheet
     * @return compiled XSLT 3.0 transformer
     * @throws SaxonApiException if the stylesheet cannot be compiled
     * @throws FileNotFoundException if the stylesheet cannot be opened
     */
    public synchronized static Xslt30Transformer makeXslt30Transformer(File xslt) throws SaxonApiException, FileNotFoundException {
        return Helper.makeXslt30Transformer(xslt, new Processor(false));
    }

    /**
     * given a string of XML code, this method prettyfies it
     * @param xml XML text
     * @return XML formatted with indentation
     */
    public static String prettyXml(String xml) {
        if (xml == null || xml.trim().length() == 0) return "";

        int stack = 0;
        StringBuilder pretty = new StringBuilder();
        String[] rows = xml.trim().replaceAll(">", ">\n").replaceAll("<", "\n<").split("\n");

        for (int i = 0; i < rows.length; i++) {
            if (rows[i] == null || rows[i].trim().length() == 0) continue;

            String row = rows[i].trim();
            if (row.startsWith("<?")) {
                pretty.append(row + "\n");
            } else if (row.startsWith("</")) {
                String indent = repeatString(--stack);
                pretty.append(indent + row + "\n");
            } else if (row.startsWith("<") && !row.endsWith("/>")) {
                String indent = repeatString(stack++);
                pretty.append(indent + row + "\n");
                if (row.endsWith("]]>")) stack--;
            } else {
                String indent = repeatString(stack);
                pretty.append(indent + row + "\n");
            }
        }

        return pretty.toString().trim();
    }

    /**
     * just a helper method for prettyXml()
     * @param stack stack used during processing
     * @return string repeated the specified number of times
     */
    private static String repeatString(int stack) {
        StringBuilder indent = new StringBuilder();
        for (int i = 0; i < stack; i++) {
            indent.append("  ");
        }
        return indent.toString();
    }
}
