package meico.mpm.elements;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.*;

/**
 * This class interfaces temporal domain with a value
 * @author Lars Engeln
 */
public class TemporalValue {
    /**
     * Enumeration of supported domains
     * @author Lars Engeln
     */
    public enum Domain {
        Unknown,
        Relative,
        Milliseconds,
        Ticks,
        //Notelength // 8th, 16th, ..
    }
    private static final Map<Domain, String> domainStrings;
    static {
        Map<Domain, String> map = new HashMap<>();
        map.put(Domain.Milliseconds, "ms");
        map.put(Domain.Relative, "%");
        map.put(Domain.Ticks, "ticks");
        //map.put(Domain.Notelength, "th");
        map.put(Domain.Unknown, "?");
        domainStrings = Collections.unmodifiableMap(map);
    }
    private static final Map<Domain, String> domainNameStrings;
    static {
        Map<Domain, String> map = new HashMap<>();
        map.put(Domain.Milliseconds, "milliseconds");
        map.put(Domain.Relative, "relative");
        map.put(Domain.Ticks, "ticks");
        //map.put(Domain.Notelength, "note length");
        map.put(Domain.Unknown, "unknown");
        domainNameStrings = Collections.unmodifiableMap(map);
    }

    private double value = 0.0;
    private Domain domain = Domain.Unknown;

    private TemporalValue relationTo = null;

    /**
     * constructor, generates an instance with initial values
     * @param value initial numeric value
     * @param domain unit in which the temporal value is expressed
     */
    private TemporalValue(double value, Domain domain) {
        setDomain(domain);
        setValue(value);
    }

    /**
     * TemporalValue factory
     * @param value initial numeric value
     * @param domain unit in which the temporal value is expressed
     * @return a new temporal value with the given unit
     */
    public static TemporalValue create(double value, Domain domain) {
        return new TemporalValue(value, domain);
    }

    /**
     * Creates a temporal value relative to the supplied value.
     * @param relativeTo temporal value that defines the relation.
     * @return a temporal value relative to the supplied value.
     */
    public static TemporalValue createInRelationTo(TemporalValue relativeTo) {
        TemporalValue temporal = new TemporalValue(relativeTo.value, Domain.Relative);
        temporal.setRelation(relativeTo);
        return temporal;
    }

    /**
     * Returns a copy of this temporal value.
     * @return a copy of this temporal value.
     */
    public TemporalValue clone() {
        TemporalValue temporal = new TemporalValue(this.value, this.domain);
        if(hasRelation())
            temporal.setRelation(this.relationTo);
        return temporal;
    }

    /**
     * return the temporal value
     * @return numeric value in the current unit
     */
    public double getValue() {
        return value;
    }

    /**
     * sets value as new temporal value
     * @param value new numeric value
     */
    public void setValue(double value) {
        this.value = value;
    }
    /**
     * sets value of temporal as new temporal value
     * @param temporal temporal value to copy the number from
     */
    public void setValue(TemporalValue temporal) {
        setValue(temporal.getValue());
        setDomain(temporal.getDomain());
    }
    /**
     * tries to set value from string, if it contains domain string, domain is set as well!
     * @param valueString text representation of the value
     */
    public void setValue(String valueString) {
        fromString(valueString);
    }

    /**
     * return the temporal domain
     * @return unit of the temporal value
     */
    public Domain getDomain() {
        return domain;
    }

    /**
     * sets domain as new temporal domain, temporal value remains untouched
     * @param domain unit in which the temporal value is expressed
     */
    public void setDomain(Domain domain) {
        if(domain == null)
            return;
        this.domain = domain;
    }

    /**
     * tries to set domain from string
     * @param domainString text identifying the temporal unit
     */
    public void setDomain(String domainString) {
        setDomain(fromDomainString(domainString));
    }

    /**
     * return the TempralValue to what this is in relation to
     * @return temporal value this value is relative to, or null if none is set
     */
    public TemporalValue getRelation() {
        return  relationTo;
    }

    /**
     * sets relation to what this is relative to. relation stack cannot be pure relative, it needs somewhen an absolute value for calculation
     * @param relation relationship to match
     */
    public void setRelation(TemporalValue relation) {
        if(!relation.hasAbsoluteRoot())
            return;
        relationTo = relation;
    }

    /**
     * removes the relation
     */
    public void removeRelation() {
        relationTo = null;
    }

    /**
     * returns if this has a relation
     * @return true if a reference temporal value is set
     */
    public boolean hasRelation() {
        return relationTo != null;
    }
    /**
     * returns if the relation stack has an absolute root
     * @return absolute root.
     */
    public boolean hasAbsoluteRoot() {
        if(!isRelative())
            return true;
        if(relationTo == null)
            return false;
        return relationTo.hasAbsoluteRoot();
    }

    /**
     * returns a TemporalValue object that is relative in its value to value.
     * @param value reference value in the same unit
     * @return value relative to the reference, or null if it cannot be computed
     */
    public TemporalValue getRelativeTo(double value) {
        TemporalValue relative = create(value, Domain.Relative);

        if(getValue() == value) {
            relative.setValue(100);
            return relative;
        }

        double greaterValue = getValue();
        double lesserValue = value;
        if(getValue() < value) {
            greaterValue = value;
            lesserValue = getValue();
        }

        double relativeValue = (lesserValue * 100) / greaterValue;
        relative.setValue(relativeValue);

        return relative;
    }
    /**
     * returns a TemporalValue object that is relative regarding its value to temporal's value.
     * @param temporal reference temporal value
     * @return value relative to the reference, or null if it cannot be computed
     */
    public TemporalValue getRelativeTo(TemporalValue temporal) {
        if(temporal == null)
            return null;
        if(hasSameDomain(temporal))
            return getRelativeTo(temporal.getValue());

        if(!isRelative() && !temporal.isRelative())
            return null;

        TemporalValue relative;
        TemporalValue absolute;

        if (temporal.isRelative()) {
            absolute = this;
            relative = temporal.clone();
        }
        else {
            absolute = temporal;
            relative = this.clone();
        }

        relative.setValue(absolute.getValue() * (relative.getValue() / 100));
        return relative;
    }

    /**
     * Returns the relative temporal value.
     * @return relative value to its absolute base.
     */
    public TemporalValue getRelativeTo() {
        TemporalValue absolute = relationTo.getAbsoluteTo();
        return getRelativeTo(absolute);
    }

    /**
     * Returns the absolute temporal value.
     * @param temporal temporal value used to resolve this value.
     * @return absolute temporal value, or null if it cannot be resolved.
     */
    public TemporalValue getAbsoluteTo(TemporalValue temporal) {
        if (temporal == null) {
            return null;
        }
        if(isRelative() && temporal.isRelative()) {
            return null;
        }
        if(!isRelative() && !temporal.isRelative()) {
            return this;
        }


        TemporalValue absolute;
        TemporalValue relative;

        if (temporal.isRelative()) {
            absolute = this.clone();
            relative = temporal;
        }
        else {
            absolute = temporal.clone();
            relative = this;
        }

        absolute.setValue((relative.getValue() * absolute.getValue()) / 100);

        return absolute;
    }

    /**
     * Returns the absolute temporal value.
     * @return absolute temporal value, or null if it cannot be resolved.
     */
    public TemporalValue getAbsoluteTo() {
        if(!hasAbsoluteRoot())
            return null;
        if(!hasRelation())  // != isRelative
            return this;

        return getAbsoluteTo(relationTo);
    }

    /**
     * set value after applying the relativValue to it
     * @param relativValue relative value to compare
     * @return resulting numeric value after applying the relative change
     */
    public double applyRelative(double relativValue) {
        setValue(getValue() * (relativValue / 100));
        return getValue();
    }
    /**
     * set value after applying the value of relativeTemporal to it
     * @param relativeTemporal relative amount expressed as a temporal value
     * @return resulting numeric value after applying the relative change
     */
    public double applyRelative(TemporalValue relativeTemporal) {
        if(!relativeTemporal.isRelative())
            return getValue();
        return applyRelative(relativeTemporal.getValue());
    }

    /**
     * adds value to this value
     * @param value amount to add
     * @return resulting numeric value
     */
    public double add(double value) {
        setValue(getValue() + value);
        return getValue();
    }

    /**
     * adds temporal's value to this value
     * @param temporal temporal amount to add
     * @return resulting numeric value
     */
    public double add(TemporalValue temporal) {
        if(hasSameDomain(temporal))
            return add(temporal.getValue());
        return getValue();
    }

    /**
     * substracts value from this value
     * @param value amount to subtract
     * @return resulting numeric value
     */
    public double subtract(double value) {
        setValue(getValue() - value);
        return getValue();
    }

    /**
     * substracts temporal's value from this value
     * @param temporal temporal amount to subtract
     * @return resulting numeric value
     */
    public double subtract(TemporalValue temporal) {
        if(hasSameDomain(temporal))
            return subtract(temporal.getValue());
        return getValue();
    }

    /**
     * returns if this value is greater than the given value
     * @param value numeric value to compare against
     * @return true if this value is greater than the argument
     */
    public boolean isGreater(double value) {
        return getValue() > value;
    }
    /**
     * returns if this value is greater than temporal's value. If temporal is not in the same Domain the result is false
     * @param temporal temporal value to compare against
     * @return true if this value is greater than the argument
     */
    public boolean isGreater(TemporalValue temporal) {
        if(hasSameDomain(temporal))
            return isGreater(temporal.getValue());
        return false;
    }
    /**
     * returns if this value is less than the given value
     * @param value numeric value to compare against
     * @return true if this value is less than the argument
     */
    public boolean isLess(double value) {
        return getValue() < value;
    }
    /**
     * returns if this value is less than temporal's value. If temporal is not in the same Domain the result is false
     * @param temporal temporal value to compare against
     * @return true if this value is less than the argument
     */
    public boolean isLess(TemporalValue temporal) {
        if(hasSameDomain(temporal))
            return isLess(temporal.getValue());
        return false;
    }

    /**
     * returns the TemporalValue with greater value of a and b. If equal, a is returned.
     * @param a first value to compare
     * @param b second value to compare
     * @return argument with the greater numeric value
     */
    public static TemporalValue getGreater(TemporalValue a, TemporalValue b) {
        if(b.isGreater(a))
            return b;
        return a;
    }
    /**
     * returns the TemporalValue a or b which is less in value. If equal, b is returned.
     * @param a first value to compare
     * @param b second value to compare
     * @return argument with the smaller numeric value
     */
    public static TemporalValue getLess(TemporalValue a, TemporalValue b) {
        if(a.isLess(b))
            return a;
        return b;
    }

    /**
     * returns if this domain is equal to temporal's domain
     * @param temporal temporal value whose unit is compared
     * @return true if both values use the same unit
     */
    public boolean hasSameDomain(TemporalValue temporal) {
        return getDomain() == temporal.getDomain();
    }

    /**
     * returns if this value is equal to temporsl's value
     * @param temporal temporal value whose number is compared
     * @return true if the numeric values are equal
     */
    public boolean hasSameValue(TemporalValue temporal) {
        return getValue() == temporal.getValue();
    }

    /**
     * returns if equal, both value and domain
     * @param temporal temporal value to compare with this one
     * @return true if the unit and numeric value match
     */
    public boolean equals(TemporalValue temporal) {
        return hasSameDomain(temporal) && hasSameValue(temporal);
    }

    /**
     * return if it is a relative value
     * @return true if the value uses the relative domain
     */
    public boolean isRelative() {
        return getDomain() == Domain.Relative;
    }

    /**
     * returns if it is in milliseconds
     * @return true if the value is expressed in milliseconds
     */
    public boolean isMilliseconds() {
        return getDomain() == Domain.Milliseconds;
    }

    /**
     * returns if it is in ticks
     * @return true if the value is expressed in score ticks
     */
    public boolean isTicks() {
        return getDomain() == Domain.Ticks;
    }

    /** TODO
     * returns if it is a note length
     * @return
     */
    /* public boolean isNoteLength() {
        return getDomain() == Domain.Notelength;
    }*/

    /**
     * returns if the domain is unknown
     * @return true if the unit of the value is unknown
     */
    public boolean isUnknown() {
        return getDomain() == Domain.Unknown;
    }

    /**
     * stringifies as value + unit
     * @return numeric value followed by the unit suffix
     */
    public String toString() {
        return Double.toString(value) + getDomainString();
    }

    /**
     * sets value and domain from string with value + unit
     * @param valueDomain unit of the value
     */
    public void fromString(String valueDomain) {
        Pattern pattern = Pattern.compile("^(\\d+)(ms|th|%|ticks|\\?)$");
        Matcher m = pattern.matcher(valueDomain);
        if (m.matches()) {
            setValue(Double.parseDouble(m.group(1)));
            setDomain(fromDomainString(m.group(2)));
            return;
        }
        try {
            setValue(Double.parseDouble(valueDomain));
        } catch (NumberFormatException e) {
            // do nothing, value remains unchanged
        }
    }

    /**
     * return this domain unit string
     * @return text representation of the current unit
     */
    public String getDomainString() {
        return toDomainString(domain);
    }

    /**
     * return the unit string regarding domain
     * @param domain unit in which the temporal value is expressed
     * @return suffix for the given temporal unit
     */
    public static String toDomainString(Domain domain) {
        return domainStrings.get(domain);
    }

    /**
     * returns the Domain regarding the unit in domainString
     * @param domainString text identifying the temporal unit
     * @return matching temporal unit, or null if the text is not recognized
     */
    public static Domain fromDomainString(String domainString) {
        for (Map.Entry<Domain, String> entry : domainStrings.entrySet()) {
            if (entry.getValue().equals(domainString)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * returns the name of domain, e.g. for displaying
     * @param domain unit in which the temporal value is expressed
     * @return name of the given temporal unit
     */
    public static String toDomainName(Domain domain) {
        return domainNameStrings.get(domain);
    }

    /**
     * returns the Domain regarding the corresponding domainName
     * @param domainName name of the temporal unit
     * @return matching temporal unit, or null if the name is not recognized
     */
    public static Domain fromDomainName(String domainName) {
        for (Map.Entry<Domain, String> entry : domainNameStrings.entrySet()) {
            if (entry.getValue().equals(domainName)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
