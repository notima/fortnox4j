package org.notima.api.fortnox.junit;

import static org.junit.Assert.*;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;

import javax.xml.bind.JAXB;

import org.junit.Test;
import org.notima.api.fortnox.FortnoxUtil;
import org.notima.api.fortnox.entities3.Offer;
import org.notima.api.fortnox.entities3.OfferRow;
import org.notima.api.fortnox.entities3.OfferRows;
import org.notima.api.fortnox.entities3.Offers;

/**
 * Offers to and from XML, without calling Fortnox.
 */
public class TestOfferXml {

	private static final String OFFER =
			"<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
			+ "<Offer><DocumentNumber>17</DocumentNumber><CustomerNumber>1001</CustomerNumber>"
			+ "<OfferDate>2026-12-01</OfferDate><ExpireDate>2026-12-31</ExpireDate>"
			+ "<OrderReference>42</OrderReference><Total>1250</Total><Sent>true</Sent>"
			+ "<OfferRows><OfferRow><ArticleNumber>A1</ArticleNumber><Description>Artikel</Description>"
			+ "<Quantity>2</Quantity><Price>500</Price><VAT>25</VAT><Total>1000</Total></OfferRow></OfferRows>"
			+ "</Offer>";

	private static final String OFFERS =
			"<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
			+ "<Offers TotalResources=\"2\" TotalPages=\"1\" CurrentPage=\"1\">"
			+ "<OfferSubset><DocumentNumber>17</DocumentNumber><OfferDate>2026-12-01</OfferDate><Total>1250</Total><Cancelled>false</Cancelled></OfferSubset>"
			+ "<OfferSubset><DocumentNumber>18</DocumentNumber><OfferDate>2026-12-02</OfferDate><Sent>true</Sent></OfferSubset>"
			+ "</Offers>";

	@Test
	public void testRead() {
		Offer o = JAXB.unmarshal(new StringReader(OFFER), Offer.class);
		assertEquals("17", o.getDocumentNumber());
		assertEquals("2026-12-01", o.getOfferDate());
		assertEquals("2026-12-31", o.getExpireDate());
		assertEquals("42", o.getOrderReference());
		assertEquals(Boolean.TRUE, o.isSent());
		OfferRow r = o.getOfferRows().getOfferRow().get(0);
		assertEquals("A1", r.getArticleNumber());
		assertEquals(2.0, r.getQuantity(), 0.0001);

		Offers list = JAXB.unmarshal(new StringReader(OFFERS), Offers.class);
		assertEquals(2, list.getOfferSubset().size());
		assertEquals(Integer.valueOf(1), list.getTotalPages());
		assertEquals(Boolean.TRUE, list.getOfferSubset().get(1).isSent());
	}

	@Test
	public void testPurgeAndWrite() {
		Offer o = JAXB.unmarshal(new StringReader(OFFER), Offer.class);
		FortnoxUtil.purgeOffer(o);
		StringWriter sw = new StringWriter();
		JAXB.marshal(o, sw);
		String xml = sw.toString().replaceAll(">\\s+<", "><");
		assertTrue(xml.contains(":Offer ") || xml.contains("<Offer>"));	// the package's namespace on the root, as for all entities
		assertTrue(xml.contains("<OfferRows><OfferRow>"));
		assertTrue(xml.contains("<Quantity>2.0</Quantity>"));
		assertFalse(xml.contains("<Total>"));
		assertFalse(xml.contains("<OrderReference>"));
		assertFalse(xml.contains("<Sent>"));
	}

	@Test
	public void testNewOffer() {
		Offer o = new Offer();
		o.setCustomerNumber("1001");
		o.setOfferRows(new OfferRows());
		o.getOfferRows().setOfferRow(new ArrayList<OfferRow>());
		OfferRow r = new OfferRow();
		r.setDescription("Konsulttimmar");
		r.setQuantity(10.0);
		r.setPrice(900.0);
		o.getOfferRows().getOfferRow().add(r);
		StringWriter sw = new StringWriter();
		JAXB.marshal(o, sw);
		Offer back = JAXB.unmarshal(new StringReader(sw.toString()), Offer.class);
		assertEquals("Konsulttimmar", back.getOfferRows().getOfferRow().get(0).getDescription());
	}

}
