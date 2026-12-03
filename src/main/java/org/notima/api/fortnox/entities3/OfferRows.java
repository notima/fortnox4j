package org.notima.api.fortnox.entities3;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;

public class OfferRows {

	private List<OfferRow> 	offerRow;

	@XmlElement(name="OfferRow")
	public List<OfferRow> getOfferRow() {
		return offerRow;
	}

	public void setOfferRow(List<OfferRow> offerRow) {
		this.offerRow = offerRow;
	}
	
}
