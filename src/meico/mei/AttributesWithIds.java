package meico.mei;

import nu.xom.Attribute;
import nu.xom.Element;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * This is a helper class for method Mei.resolveCopyofs(). It collects all
 * attributes in the specified subtree and sorts them into HashMaps depending
 * on whether they are IDs, copyof/sameas or other references.
 * @author Lars Engeln
 */
class AttributesWithIds {
    private final Element root;
    private HashMap<Attribute, String> copyofs = new HashMap<>();
    private final HashMap<String, Attribute> ids = new HashMap<>();
    private final HashMap<String, ArrayList<Attribute>> references = new HashMap<>();

    /**
     * constructor
     * @param root root element to process
     */
    public AttributesWithIds(Element root) {
        assert root != null;
        this.root = root;

        this.root.query("descendant-or-self::*").forEach(node -> {
            Element element = (Element) node;
            for (int a = 0; a < element.getAttributeCount(); ++a) {
                Attribute attribute = element.getAttribute(a);

                if ((attribute.getType() == Attribute.Type.ID) || (attribute.getLocalName().equals("id"))) {
                    this.ids.put(attribute.getValue(), attribute);
                    continue;
                }
                if (attribute.getLocalName().equals("copyof") || attribute.getLocalName().equals("sameas")) {
                    this.copyofs.put(attribute, attribute.getValue().substring(1)); // get the ID string without the #
                    continue;
                }
                if (attribute.getValue().startsWith("#")) {
                    String id = attribute.getValue().substring(1);
                    ArrayList<Attribute> attList = this.references.computeIfAbsent(id, k -> new ArrayList<>());
                    attList.add(attribute);
                }
            }
        });
//        System.out.println("copyof set size " + this.copyofs.size());
//        System.out.println("id set size " + this.ids.size());
//        System.out.println("reference set size " + this.references.size());
    }

    /**
     * Returns the attributes that reference each XML ID.
     * @return indexed attributes or elements.
     */
    public HashMap<String, ArrayList<Attribute>> getReferences() {
        return this.references;
    }

    /**
     * getter for the copyofs HashMap
     * @return collected copyof attributes
     */
    public HashMap<Attribute, String> getCopyofs() {
        return this.copyofs;
    }

    /**
     * Rebuilds the copy-of and same-as reference index from the current XML subtree.
     */
    public void updateCopyofs() {
        this.copyofs = new HashMap<>();
        this.root.query("descendant-or-self::*").forEach(node -> {
            Element element = (Element) node;
            for (int a = 0; a < element.getAttributeCount(); ++a) {
                Attribute attribute = element.getAttribute(a);

                if (attribute.getLocalName().equals("copyof") || attribute.getLocalName().equals("sameas")) {
                    this.copyofs.put(attribute, attribute.getValue().substring(1)); // get the ID string without the #
                    continue;
                }
            }
        });
    }

    /**
     * find element by ID
     * @param id XML ID of the element
     * @return element with that XML ID, or null if none matches
     */
    public Element getElementById(String id) {
        Attribute attribute = this.ids.get(id);
        return (attribute == null) ? null : (Element) attribute.getParent();
    }
}
