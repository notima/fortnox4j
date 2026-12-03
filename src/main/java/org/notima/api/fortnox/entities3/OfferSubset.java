package org.notima.api.fortnox.entities3;

import javax.xml.bind.annotation.XmlElement;

/**
 * An offer as listed by /3/offers.
 */
public class OfferSubset implements OfferInterface {

	private Boolean	cancelled;
	private String	currency;
	private String	customerName;
	private String	customerNumber;
	private String	documentNumber;
	private String	offerDate;
	private String	project;
	private Boolean	sent;
	private Double	total;

	@XmlElement(name="Cancelled")
	public Boolean isCancelled() {
		return cancelled;
	}
	public void setCancelled(Boolean cancelled) {
		this.cancelled = cancelled;
	}

	@XmlElement(name="Currency")
	public String getCurrency() {
		return currency;
	}
	public void setCurrency(String currency) {
		this.currency = currency;
	}

	@XmlElement(name="CustomerName")
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	@XmlElement(name="CustomerNumber")
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}

	@XmlElement(name="DocumentNumber")
	public String getDocumentNumber() {
		return documentNumber;
	}
	public void setDocumentNumber(String documentNumber) {
		this.documentNumber = documentNumber;
	}

	@XmlElement(name="OfferDate")
	public String getOfferDate() {
		return offerDate;
	}
	public void setOfferDate(String offerDate) {
		this.offerDate = offerDate;
	}

	@XmlElement(name="Project")
	public String getProject() {
		return project;
	}
	public void setProject(String project) {
		this.project = project;
	}

	@XmlElement(name="Sent")
	public Boolean isSent() {
		return sent;
	}
	public void setSent(Boolean sent) {
		this.sent = sent;
	}

	@XmlElement(name="Total")
	public Double getTotal() {
		return total;
	}
	public void setTotal(Double total) {
		this.total = total;
	}

}
