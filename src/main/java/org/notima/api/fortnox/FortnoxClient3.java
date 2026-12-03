package org.notima.api.fortnox;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.xml.bind.JAXB;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.XMLGregorianCalendar;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.methods.RequestBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;
import org.notima.api.fortnox.clients.FortnoxCredentials;
import org.notima.api.fortnox.entities3.Account;
import org.notima.api.fortnox.entities3.AccountSubset;
import org.notima.api.fortnox.entities3.Accounts;
import org.notima.api.fortnox.entities3.Article;
import org.notima.api.fortnox.entities3.Articles;
import org.notima.api.fortnox.entities3.Authorization;
import org.notima.api.fortnox.entities3.CompanySetting;
import org.notima.api.fortnox.entities3.CostCenter;
import org.notima.api.fortnox.entities3.CostCenters;
import org.notima.api.fortnox.entities3.Currency;
import org.notima.api.fortnox.entities3.Customer;
import org.notima.api.fortnox.entities3.CustomerSubset;
import org.notima.api.fortnox.entities3.Customers;
import org.notima.api.fortnox.entities3.ErrorInformation;
import org.notima.api.fortnox.entities3.FinancialYearSubset;
import org.notima.api.fortnox.entities3.FinancialYears;
import org.notima.api.fortnox.entities3.FortnoxFile;
import org.notima.api.fortnox.entities3.Invoice;
import org.notima.api.fortnox.entities3.InvoicePayment;
import org.notima.api.fortnox.entities3.InvoicePayments;
import org.notima.api.fortnox.entities3.InvoiceRow;
import org.notima.api.fortnox.entities3.InvoiceSubset;
import org.notima.api.fortnox.entities3.Invoices;
import org.notima.api.fortnox.entities3.LockedPeriod;
import org.notima.api.fortnox.entities3.ModeOfPayment;
import org.notima.api.fortnox.entities3.ModeOfPaymentSubset;
import org.notima.api.fortnox.entities3.ModesOfPayments;
import org.notima.api.fortnox.entities3.Order;
import org.notima.api.fortnox.entities3.OrderRow;
import org.notima.api.fortnox.entities3.OrderSubset;
import org.notima.api.fortnox.entities3.Offer;
import org.notima.api.fortnox.entities3.OfferRow;
import org.notima.api.fortnox.entities3.OfferSubset;
import org.notima.api.fortnox.entities3.Offers;
import org.notima.api.fortnox.entities3.Orders;
import org.notima.api.fortnox.entities3.PreDefinedAccount;
import org.notima.api.fortnox.entities3.PreDefinedAccountSubset;
import org.notima.api.fortnox.entities3.PreDefinedAccounts;
import org.notima.api.fortnox.entities3.Price;
import org.notima.api.fortnox.entities3.PriceList;
import org.notima.api.fortnox.entities3.PriceLists;
import org.notima.api.fortnox.entities3.Prices;
import org.notima.api.fortnox.entities3.Project;
import org.notima.api.fortnox.entities3.Projects;
import org.notima.api.fortnox.entities3.Supplier;
import org.notima.api.fortnox.entities3.SupplierInvoice;
import org.notima.api.fortnox.entities3.SupplierInvoices;
import org.notima.api.fortnox.entities3.SupplierSubset;
import org.notima.api.fortnox.entities3.Suppliers;
import org.notima.api.fortnox.entities3.TermsOfDeliveries;
import org.notima.api.fortnox.entities3.TermsOfDelivery;
import org.notima.api.fortnox.entities3.TermsOfPayment;
import org.notima.api.fortnox.entities3.TermsOfPayments;
import org.notima.api.fortnox.entities3.VatInfo;
import org.notima.api.fortnox.entities3.Voucher;
import org.notima.api.fortnox.entities3.VoucherFileConnection;
import org.notima.api.fortnox.entities3.VoucherSeries;
import org.notima.api.fortnox.entities3.VoucherSeriesCollection;
import org.notima.api.fortnox.entities3.VoucherSeriesSubset;
import org.notima.api.fortnox.entities3.Vouchers;
import org.notima.api.fortnox.entities3.WareHouseTenant;
import org.notima.api.fortnox.entities3.WriteOffs;
import org.notima.api.fortnox.exception.ArticleNotFoundException;
import org.notima.api.fortnox.oauth2.FortnoxOAuth2Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

/**
 * Client class for communicating with Fortnox.
 * 
 * Copyright 2019-2021 Notima System Integration AB (Sweden)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * 
 * @author Daniel Tamm
 *
 */
public class FortnoxClient3 {

	private String		m_baseUrl = "https://api.fortnox.se";
	private String		m_redirectUri = null;
	private FortnoxCredentialsProvider credentialsProvider;
	
	public static String		s_dfmtStr = "yyyy-MM-dd";
	public static DateFormat	s_dfmt = new SimpleDateFormat(s_dfmtStr);
	
	// A map used to quickly lookup a customer using tax id
	private Map<String, CustomerSubset>	m_customerTaxIdLookupMap;
	// A map used to quickly lookup a supplier using tax id
	private Map<String, SupplierSubset> m_supplierTaxIdLookupMap;
	// Class to help manage VAT rules and settings
	private FortnoxVATManager			vatManager;

	// Get logger
	protected Logger	logger = LoggerFactory.getLogger(FortnoxClient3.class);
	
	// Variables for rate limiting
	protected Long		firstCall;
	protected Long		lastCall;
	protected long		totalCalls = 0;
	protected long		minMillisBetweenCalls = 310;	// Max 3,33 calls / second
	
	/**
	 * Flag to say if articles should be used on invoices / orders
	 */
	private boolean		useArticles = true;
	
	
	public static Date getAsDate(String dateString) throws ParseException {
		if (dateString==null) return null;
		return s_dfmt.parse(dateString);
	}
	
	/**
	 * Create FortnoxClient using default configuration file (if found).
	 * 
	 * Configuration file can be set using
	 * 
	 * -DFortnox4JFile=//file
	 * 
	 * or environment variable
	 * 
	 * export FORTNOX4JFILE=//file
	 * 
	 * @param credentialsProvider			The key provider that will be used to retrieve the access token
	 */
	public FortnoxClient3(FortnoxCredentialsProvider credentialsProvider) {
		setKeyProvider(credentialsProvider);
	}

	/**
	 * Set a new key provider for the client and inits the client.
	 * 
	 * @param credentialsProvider	The new key provider
	 */
	private void setKeyProvider(FortnoxCredentialsProvider credentialsProvider) {
		this.credentialsProvider = credentialsProvider;
		m_customerTaxIdLookupMap = null;
		m_supplierTaxIdLookupMap = null;
		vatManager = new FortnoxVATManager(this);
	}
	
	public boolean hasClientSecret() {
		String clientSecret = null;
		FortnoxCredentials fc = null;
		try {
			fc = credentialsProvider.getCredentials();			
			clientSecret = fc.getClientSecret();
		} catch (Exception e) {
			e.printStackTrace();
		}
		if (clientSecret==null && credentialsProvider.hasDefaultClientSecret()) {
			clientSecret = credentialsProvider.getDefaultClientSecret();
			if (fc!=null) {
				fc.setClientSecret(clientSecret);
			}
		}
		return clientSecret!=null && clientSecret.trim().length()>0;
	}
	
	/**
	 * @return	True if a key can be retrieved from the key provider
	 */
	public boolean hasCredentials() {
		FortnoxCredentials credentials;
		try {
			credentials = credentialsProvider.getCredentials();
			if(credentials != null) {
				if(credentials.getAccessToken() != null || credentials.getLegacyToken() != null)
					return true;
			}
		} catch (Exception e) {
		}
		return false;
	}

	/**
	 * Gets legacy access token from an auth code (API-code) and client secret.
	 * 
	 * @param authCode			The auth code supplied by the Fortnox client.
	 * @param clientSecret		The secret to access the API.
	 * @return					The access token if successful.
	 * @throws Exception		If something goes wrong.
	 */
	public String getLegacyAccessToken(String authCode, String clientSecret) throws Exception {
		
		Map<String,String> headers = new TreeMap<String,String>();
		headers.put("Authorization-Code", authCode);
		headers.put("Client-Secret", clientSecret);
		
		// Use any call to request the access token.
		StringBuffer result = callFortnox("/customers", "", null, headers, null);
		
		StringReader strReader = new StringReader(result.toString());
		// If auth code and client secret don't match, a 404 error is returned.
		if (result.toString().startsWith("404")) {
			throw new FortnoxException("404: Failed to retrieve access token for API-code " + authCode);
		}
		
		ErrorInformation err = checkIfError(result);
		if (err!=null) {
			throw new FortnoxException(err);
		}
		
		Authorization auth = JAXB.unmarshal(strReader, Authorization.class);
		
		return auth.getAccessToken();
		
	}
	
	public StringBuffer postFortnox(String route, StringBuffer postContents) throws Exception {
		return callFortnox(route, null, postContents, null, "POST");
	}
	
	public StringBuffer putFortnox(String route, StringBuffer putContents) throws Exception {
		return callFortnox(route, null, putContents, null, "PUT");
	}
	
	public StringBuffer getFortnox(String route, StringBuffer putContents) throws Exception {
		return callFortnox(route, null, putContents, null, "GET");
	}
	
	public StringBuffer deleteFortnox(String route, StringBuffer deleteContents) throws Exception {
		return callFortnox(route, null, deleteContents, null, "DELETE");
	}
	
	private StringBuffer callFortnox(String cmd, String getStr, StringBuffer postContents) throws Exception {
		return (callFortnox(cmd, getStr, postContents, null, null));
	}
	
	/**
	 * Method for calling Fortnox web interface.
	 * NOTE! To call this method, the token and database must be set first.
	 * Returns a byte buffer as the result is treated as raw data (octetstream)
	 * 
	 * @param cmd				The command. For instance: set_contact.
	 * @param getStr			If the command is a "get" command. I e fetch information
	 * 							from Fortnox, only get-parameters are necessary.
	 * @param postContents		If an xml-struct must be posted, the xml struct is
	 * 							placed here.
	 * @param headers			Headers
	 * @return					The reply from the web server.
	 * @throws Exception
	 * 
	 * @see		setToken(String)
	 * @see		setDatabase(String)
	 */
	private ByteBuffer callFortnoxOctetStream(String cmd, String getStr, StringBuffer postContents, Map<String,String> headers, String method) throws Exception {
		ByteBuffer result = null;
		
		rateLimit();
		
		CloseableHttpClient httpClient = HttpClients.createDefault();
		
		// Create url
		String urlStr = m_baseUrl + "/3";
		if (cmd!=null)
			urlStr += cmd;
		// If we have a get command, append it to the URL.
		if (getStr!=null)
			urlStr = urlStr + getStr;
		HttpUriRequest request;
		
		// Create a headers map if it wasn't supplied
		if (headers==null) {
			headers = new TreeMap<String, String>();
		}
		
		boolean put = "PUT".equalsIgnoreCase(method);
		boolean delete = "DELETE".equalsIgnoreCase(method);
		if (postContents!=null) {
			// If there are xml content to be posted. Create a post/put request
			// and create a name value pair using 'xml' as the name.
			if (put) {
				request = new HttpPut(urlStr);
			} else if (delete) {
				request = new HttpDelete(urlStr);
			} else {
				request = new HttpPost(urlStr);
			}
			StringEntity entity = new StringEntity(postContents.toString(), HTTP.UTF_8);
			if (!put)
				((HttpPost)request).setEntity(entity);
			else 
				((HttpPut)request).setEntity(entity);
			
			headers.put("Content-Type", "application/xml");
			
			logger.debug("Posting: \n" + postContents + "\nto " + urlStr);
			
		} else {
			// If there are no xml content, just create a get/put request.
			if (put)
				request = new HttpPut(urlStr);
			else
				request = new HttpGet(urlStr);
			logger.debug((put ? "Putting" : "Getting url") + ": " + urlStr);
		}

		headers.putAll(getAuthorizationHeaders());		

		// Set headers
		if (headers!=null) {
			for (String s : headers.keySet()) {
				request.setHeader(s, headers.get(s));
			}
		}
		
		// We want XML in return
		request.setHeader("Accept", "application/xml");
		
		// Read response
		HttpResponse response = httpClient.execute(request);
		HttpEntity entity = response.getEntity();
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		InputStream is = entity.getContent();
		int nRead;
		byte[] data = new byte[1024];
		while ((nRead = is.read(data, 0, data.length))!=-1) {
			buffer.write(data, 0, nRead);
		}
		
		buffer.flush();
		result = ByteBuffer.wrap(buffer.toByteArray());
		
		// Mark that the content is consumed.
		EntityUtils.consume(entity);

		logger.debug("Received octet-stream with " + buffer.size() + " bytes");
		
		// Max 3 requests per second.
		registerCall();
		
		// Max 16 requests per second. Call a sleep here
		// Thread.sleep(100);
		// Return response
		return(result);
	}

	/**
	 * Method for calling Fortnox web interface.
	 * call will be made to api.fortnox.se/3
	 * NOTE! To call this method, the token and database must be set first.
	 * 
	 * @param cmd				The command. For instance: set_contact.
	 * @param getStr			If the command is a "get" command. I e fetch information
	 * 							from Fortnox, only get-parameters are necessary.
	 * @param postContents		If an xml-struct must be posted, the xml struct is
	 * 							placed here.
	 * @param headers			Headers
	 * @return					The reply from the web server.
	 * @throws Exception
	 * 
	 * @see		setToken(String)
	 * @see		setDatabase(String)
	 */
	private StringBuffer callFortnox(String cmd, String getStr, StringBuffer postContents, Map<String,String> headers, String method) throws Exception {
		return callFortnox("/3", cmd, getStr, postContents, headers, method);
	}

	/**
	 * Method for calling Fortnox web interface.
	 * NOTE! To call this method, the token and database must be set first.
	 * 
	 * @param cmd				The command. For instance: set_contact.
	 * @param getStr			If the command is a "get" command. I e fetch information
	 * 							from Fortnox, only get-parameters are necessary.
	 * @param postContents		If an xml-struct must be posted, the xml struct is
	 * 							placed here.
	 * @param headers			Headers
	 * @return					The reply from the web server.
	 * @throws Exception
	 * 
	 * @see		setToken(String)
	 * @see		setDatabase(String)
	 */
	private StringBuffer callFortnox(String apiPath, String cmd, String getStr, StringBuffer postContents, Map<String,String> headers, String method) throws Exception {
		StringBuffer result = new StringBuffer();
		
		rateLimit();
		
		CloseableHttpClient httpClient = HttpClients.createDefault();
		
		// Create url
		String urlStr = m_baseUrl + apiPath;
		if (cmd!=null)
			urlStr += cmd;
		// If we have a get command, append it to the URL.
		if (getStr!=null)
			urlStr = urlStr + getStr;
		HttpUriRequest request;

		// Create a headers map if it wasn't supplied
		if (headers==null) {
			headers = new TreeMap<String, String>();
		}
		
		boolean put = "PUT".equalsIgnoreCase(method);
		boolean delete = "DELETE".equalsIgnoreCase(method);
		if (postContents!=null) {
			// If there are xml content to be posted. Create a post/put request
			// and create a name value pair using 'xml' as the name.
			if (put) {
				request = new HttpPut(urlStr);
			} else if (delete) {
				request = new HttpDelete(urlStr);
			} else {
				request = new HttpPost(urlStr);
			}
			StringEntity entity = new StringEntity(postContents.toString(), HTTP.UTF_8);
			if (!put)
				((HttpPost)request).setEntity(entity);
			else 
				((HttpPut)request).setEntity(entity);
			
			headers.put("Content-Type", "application/xml");
			
			logger.debug("Posting: \n" + postContents + "\nto " + urlStr);
			
		} else {
			// If there are no xml content, just create a get/put request.
			if (put)
				request = new HttpPut(urlStr);
			else if (delete) {
				request = new HttpDelete(urlStr);
			} else
				request = new HttpGet(urlStr);
			logger.debug((put ? "Putting" : (delete ? "Deleting " : "Getting url")) + ": " + urlStr);
		}

		if(headers.get("Authorization-Code") == null) {
			headers.putAll(getAuthorizationHeaders());
		}

		// Set headers
		if (headers!=null) {
			for (String s : headers.keySet()) {
				request.setHeader(s, headers.get(s));
			}
		}
		
		// We want XML in return
		request.setHeader("Accept", "application/xml");
		
		// Read response
		HttpResponse response = httpClient.execute(request);
		
		// Check for too many requests
		StatusLine sl = response.getStatusLine();
		if (sl.getStatusCode()==429) {
			// Delay for 30 seconds
			rateLimit(30);
			response = httpClient.execute(request);
		}
		
		HttpEntity entity = response.getEntity();
		if (entity!=null) { // No content (when deleting for instance)

			
			BufferedReader rd = new BufferedReader(new InputStreamReader(entity.getContent()));
			String line;
			while ((line=rd.readLine())!=null) {
				result.append(line + "\n");
			}
			// Mark that the content is consumed.
			EntityUtils.consume(entity);
		
			// Max size of log (in case sent to syslog) is 64 K
			logger.debug("Received reply: \n" + result.substring(0, Math.min(50000, result.length())));
			
		} else {
			logger.debug("No content");
		}
		
		// Max 3 requests per second.
		registerCall();
		
		// Max 16 requests per second. Call a sleep here
		// Thread.sleep(100);
		// Return response
		return(result);
	}

	public FortnoxCredentials getCurrentCredentials() throws Exception {
		FortnoxCredentials credentials = credentialsProvider.getCredentials();
		
		if (credentials!=null) {
			
			if(credentials.getAuthorizationCode() != null) {
				credentials = FortnoxOAuth2Client.getAccessToken(credentials.getClientId(), credentials.getClientSecret(), credentials.getAuthorizationCode(), m_redirectUri);
				credentialsProvider.setCredentials(credentials);
			}
			
		}
		
		
		return credentials;
	}
	
	private Map<? extends String, ? extends String> getAuthorizationHeaders() throws Exception {
		FortnoxCredentials credentials = getCurrentCredentials();
		if (credentials==null) {
			logger.error("No credentials found for " + credentialsProvider.getOrgNo());
			return new TreeMap<String, String>();
		}
		if (!credentials.hasLegacyToken() && credentials.hasAccessToken()) {
			credentials = updateCredentials(credentials);
		}
		logger.debug("Got credential: " + credentials.toString());

		if(credentials.getLegacyToken() != null) {
			return getLegacyAuthorizationHeaders(credentials.getLegacyToken(), credentials.getClientSecret());
		} 
		else if(credentials.getAccessToken() != null) {
			return getBearerTokenHeader(credentials);
		}
		logger.warn("No authorization headers created.");
		return new TreeMap<String, String>();
	}

	private FortnoxCredentials updateCredentials(FortnoxCredentials credentials) throws FortnoxAuthenticationException, Exception {
		if(credentials.isRefreshLocked()) {
			logger.warn("Credentials for " + credentials.getOrgNo() + " will not be refreshed because they are locked.");
			return credentials;
		}
		if (!isExpired(credentials)) return credentials;
		// Another client sharing the credentials may be refreshing them: the refresh token can be
		// used once only, so read them again under the lock and refresh only if still needed.
		try (java.io.Closeable lock = credentialsProvider.lockForRefresh()) {
			FortnoxCredentials current = credentialsProvider.getCredentials();
			if (current!=null) credentials = current;
			if (isExpired(credentials) && !credentials.isRefreshLocked()) {
				logger.info("Refreshing credentials for " + credentials.getOrgNo());
				credentials = FortnoxOAuth2Client.refreshAccessToken(getClientId(credentials), getClientSecret(credentials), credentials.getRefreshToken());
				credentialsProvider.setCredentials(credentials);
			}
		}
		return credentials;
	}

	private static boolean isExpired(FortnoxCredentials credentials) {
		return credentials.getLastRefresh() + (credentials.getExpiresIn() * 1000) < new Date().getTime();
	}

	private String getClientId(FortnoxCredentials credentials) {
		String clientId = credentials.getClientId();
		if (clientId==null) {
			clientId = credentialsProvider.getDefaultClientId();
		}
		return clientId;
	}
	
	private String getClientSecret(FortnoxCredentials credentials) {
		String secret = credentials.getClientSecret();
		if (secret==null) {
			secret = credentialsProvider.getDefaultClientSecret();
		}
		return secret;
	}
	
	private Map<? extends String, ? extends String> getBearerTokenHeader(FortnoxCredentials key) {
		Map<String, String> headers = new HashMap<String, String>();
		headers.put("Authorization", "Bearer " + key.getAccessToken());
		return headers;
	}

	private Map<? extends String, ? extends String> getLegacyAuthorizationHeaders(String accessToken, String clientSecret) {
		Map<String, String> headers = new HashMap<String, String>();
		headers.put("Access-Token", accessToken);
		headers.put("Client-Secret", clientSecret);
		return headers;
	}
	
	public org.notima.api.fortnox.entities3.Order getOrder(String orderNo) throws Exception {

		org.notima.api.fortnox.entities3.Order o = new org.notima.api.fortnox.entities3.Order();
		
		String getStr = URLEncoder.encode(orderNo, "UTF-8");
		StringBuffer result = callFortnox("/orders/" + getStr, null, null);
		
		ErrorInformation e = checkIfError(result);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			o = JAXB.unmarshal(in, o.getClass());
	        return(o); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	public Orders getOrders(String filter) throws Exception {
		
		Orders r = getOrders(filter, 0);
		if (r.getOrderSubset()==null) r.setOrderSubset(new ArrayList<OrderSubset>());
		int currentPage = 1;
		int totalPages = r.getTotalPages()!=null ? r.getTotalPages() : 1;
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			Orders subset = getOrders(filter, currentPage+1);
			if (subset.getOrderSubset()!=null) r.getOrderSubset().addAll(subset.getOrderSubset());
			currentPage = subset.getCurrentPage()!=null ? subset.getCurrentPage() : currentPage+1;
		}
		
		return r;
	}
	
	public Orders getOrders(String filter, int page) throws Exception {
		
		// Create request
		// Include the filter word if the filter is not a search (containing key/values)
		String filterWord = filter!=null && filter.contains("=") ? "" : "filter=";
		String getStr = "/orders/" + (filter!=null&&filter.trim().length()>0 ? "?" + filterWord + filter.trim() : "");
		String param = (page>0 ? ((filter!=null&&filter.trim().length()>0 ? "&" : "?") + "page=" + page) : null);
		
		StringBuffer result = callFortnox(getStr, param , null);
		ErrorInformation e = checkIfError(result);
		Orders r = new Orders();

		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in, r.getClass());
			
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
		
	}

	/**
	 * Gets an offer.
	 *
	 * @param offerNo			The document number of the offer.
	 * @return					The offer.
	 * @throws Exception		If something goes wrong, ie the offer isn't found.
	 */
	public Offer getOffer(String offerNo) throws Exception {

		String getStr = URLEncoder.encode(offerNo, "UTF-8");
		StringBuffer result = callFortnox("/offers/" + getStr, null, null);
		ErrorInformation e = checkIfError(result);
		if (e!=null) {
			throw new FortnoxException(e);
		}
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
		return JAXB.unmarshal(in, Offer.class);

	}

	/**
	 * Gets all offers matching the filter, all pages.
	 *
	 * @param filter			A filter (see FortnoxConstants.FILTER_OFFER_*), or query parameters
	 * 							(ie {@code "fromdate=2026-01-01&lastmodified=..."}, possibly
	 * 							{@code "filter=notcompleted&..."}), or null for all.
	 * @return					The offers.
	 * @throws Exception		If something goes wrong.
	 */
	public Offers getOffers(String filter) throws Exception {

		Offers r = getOffers(filter, 0);
		if (r.getOfferSubset()==null) r.setOfferSubset(new ArrayList<OfferSubset>());
		int currentPage = 1;
		int totalPages = r.getTotalPages()!=null ? r.getTotalPages() : 1;
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			Offers subset = getOffers(filter, currentPage+1);
			if (subset.getOfferSubset()!=null) r.getOfferSubset().addAll(subset.getOfferSubset());
			currentPage = subset.getCurrentPage()!=null ? subset.getCurrentPage() : currentPage+1;
		}
		return r;

	}

	/**
	 * Gets a page of offers matching the filter.
	 *
	 * @param filter			A filter, or null for all.
	 * @param page				The page, 0 for the first.
	 * @return					The offers of the page.
	 * @throws Exception		If something goes wrong.
	 */
	public Offers getOffers(String filter, int page) throws Exception {

		// Include the filter word if the filter is not a search (containing key/values)
		String filterWord = filter!=null && filter.contains("=") ? "" : "filter=";
		String getStr = "/offers/" + (filter!=null&&filter.trim().length()>0 ? "?" + filterWord + filter.trim() : "");
		String param = (page>0 ? ((filter!=null&&filter.trim().length()>0 ? "&" : "?") + "page=" + page) : null);

		StringBuffer result = callFortnox(getStr, param , null);
		ErrorInformation e = checkIfError(result);
		if (e!=null) {
			throw new FortnoxException(e);
		}
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
		return JAXB.unmarshal(in, Offers.class);

	}

	/**
	 * Creates or updates an offer. If the offer has a document number it is updated,
	 * otherwise a new offer is created.
	 *
	 * Read only fields (totals, calculated values etc.) must be null, set only
	 * what should be written; see {@link FortnoxUtil#purgeOffer(Offer)}.
	 *
	 * @param offer				The offer to save.
	 * @return					The offer as saved by Fortnox.
	 * @throws Exception		If something goes wrong.
	 */
	public Offer setOffer(Offer offer) throws Exception {

		StringWriter result = new StringWriter();
		String offerDocumentNo = offer.getDocumentNumber()!=null ? offer.getDocumentNumber().trim() : null;

		if (offer.getOfferRows()!=null && offer.getOfferRows().getOfferRow()!=null) {
			for (OfferRow r : offer.getOfferRows().getOfferRow()) {
				r.setTotal(null);
				if (r.getDescription()!=null) {
					r.setDescription(r.getDescription().replace('|', ';'));
					r.setDescription(r.getDescription().substring(0, Math.min(r.getDescription().length(), 50)));
					r.setDescription(FortnoxUtil.removeNonAllowedCharacters(r.getDescription()));
				}
				if (!useArticles) {
					r.setArticleNumber(null);
				}
			}
		}

		JAXB.marshal(offer, result);

		StringBuffer output = callFortnox("/offers" +
				(offerDocumentNo!=null && offerDocumentNo.length()>0 ? "/" + offerDocumentNo : ""),
				null,
				result.getBuffer(),
				null,
				(offerDocumentNo!=null && offerDocumentNo.length()>0 ? "put" : null)
				);

		ErrorInformation e = checkIfError(output);
		if (e!=null) {
			logger.error(result.toString() + " : " + e.getMessage());
			throw new FortnoxException(e);
		}

		Offer out = null;
		if (output!=null && output.length()>0) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
			out = JAXB.unmarshal(in, Offer.class);
		}
		return out;
	}

	/**
	 * Performs a PUT action on an offer (see FortnoxConstants.ACTION_OFFER_*).
	 *
	 * @param offerNo			The offer.
	 * @param action			The action.
	 * @return					The response: an offer, or for createorder an order and for
	 * 							createinvoice an invoice.
	 * @throws Exception		If something goes wrong.
	 */
	public String offerPutAction(String offerNo, String action) throws Exception {
		return performAction(true, "offers", offerNo, action);
	}

	/**
	 * Creates an order of an offer. Fortnox sets the offer's OrderReference.
	 *
	 * @param offerNo			The offer.
	 * @return					The order created.
	 * @throws Exception		If something goes wrong.
	 */
	public Order createOrderFromOffer(String offerNo) throws Exception {
		String result = offerPutAction(offerNo, FortnoxConstants.ACTION_OFFER_CREATEORDER);
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.getBytes()), "UTF-8"));
		return JAXB.unmarshal(in, Order.class);
	}

	/**
	 * Creates an invoice of an offer directly, without an order.
	 *
	 * @param offerNo			The offer.
	 * @return					The invoice created.
	 * @throws Exception		If something goes wrong.
	 */
	public Invoice createInvoiceFromOffer(String offerNo) throws Exception {
		String result = offerPutAction(offerNo, FortnoxConstants.ACTION_OFFER_CREATEINVOICE);
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.getBytes()), "UTF-8"));
		return JAXB.unmarshal(in, Invoice.class);
	}

	/**
	 * Cancels an offer.
	 *
	 * @param offerNo			The offer.
	 * @return					The cancelled offer.
	 * @throws Exception		If something goes wrong.
	 */
	public Offer cancelOffer(String offerNo) throws Exception {
		return offerFromAction(offerNo, FortnoxConstants.ACTION_OFFER_CANCEL);
	}

	/**
	 * Marks an offer as sent (externalprint), ie when it's sent by other means than Fortnox.
	 *
	 * @param offerNo			The offer.
	 * @return					The offer.
	 * @throws Exception		If something goes wrong.
	 */
	public Offer setOfferSent(String offerNo) throws Exception {
		return offerFromAction(offerNo, FortnoxConstants.ACTION_OFFER_EXTERNALPRINT);
	}

	private Offer offerFromAction(String offerNo, String action) throws Exception {
		String result = offerPutAction(offerNo, action);
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.getBytes()), "UTF-8"));
		return JAXB.unmarshal(in, Offer.class);
	}

	/**
	 * Bookkeeps an invoice if not already bookkeeped.
	 * 
	 * @param invoiceNo			The invoice to bookkeep.
	 * @return					true if the action was successful.
	 * @throws Exception		If something goes wrong.
	 */
	public String bookkeepInvoice(String invoiceNo) throws Exception {
		
		return performAction(true, "invoice", invoiceNo, FortnoxConstants.ACTION_INVOICE_BOOKKEEP);		
		
	}

	/**
	 * Sets an invoice to warehouse ready
	 * 
	 * @param invoiceNo			The invoice to mark as warehouse ready
	 * @return					True if the action was successful.
	 * @throws Exception		If something goes wrong.
	 * @throws FortnoxInvoiceException	If something goes wrong.
	 */
	public Invoice warehouseReadyInvoice(String invoiceNo) throws Exception, FortnoxInvoiceException {
		
		String invoiceXml = null;
		
		try {
			invoiceXml = performAction(true, "invoice", invoiceNo, FortnoxConstants.ACTION_WAREHOUSE_READY);
		} catch (FortnoxException eee) {
			throw new FortnoxInvoiceException(eee.getErrorInformation(), invoiceNo);
		}
		
		StringBuffer result = new StringBuffer(invoiceXml);
		
		ErrorInformation e = checkIfError(result);
		Invoice c;
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = (org.notima.api.fortnox.entities3.Invoice)JAXB.unmarshal(in, Invoice.class); //NOI18N
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_INVOICE.equals(e.getCode())) {
				return null;
			}
			throw new FortnoxInvoiceException(e, invoiceNo);
		}
		
	}
	
	
	/**
	 * Pays a customer invoice on date with given amount.
	 * 
	 * @param invoiceNo				The invoice number of the invoice to pay.
	 * @param modeOfPayment			The mode of payment to use
	 * @param payDate				The pay date
	 * @param amount				The amount to pay in the same currency as the invoice currency. If amount is zero and there are no writeoffs
	 * 								nothing will happen.
	 * @param writeOffs				If there should be any writeoffs. Can be null.
	 * @param bookkeepPayment		If the payment should be immediately bookkeeped.
	 * @return						The invoice payment. If no payment was created because it was zero, null is returned.
	 * @throws Exception 			If something goes wrong.
	 */	
	public InvoicePayment payCustomerInvoice(
			Integer invoiceNo, 
			ModeOfPayment modeOfPayment,
			Date payDate,
			Double amount,
			WriteOffs writeOffs,
			boolean bookkeepPayment) throws Exception {

		InvoicePayment pmt = new InvoicePayment();
		
		// Lookup the invoice
		Invoice invoice = getInvoice(invoiceNo.toString());
		if (invoice==null) {
			throw new Exception("Can't pay invoice " + invoiceNo + " since it doesn't exist.");
		}
		
		pmt.setInvoiceNumber(invoiceNo);
		
		// Check invoice date. Set payment date to invoice date if payment
		// has a date earlier than the invoice.
		// If this behavior is unwanted, correct the accounting before calling payCustomerInvoice.
		Date invoiceDate = FortnoxClient3.s_dfmt.parse(invoice.getInvoiceDate()); 
		if (invoiceDate.after(payDate)) {
			pmt.setPaymentDate(FortnoxClient3.s_dfmt.format(invoiceDate));
		} else {
			pmt.setPaymentDate(FortnoxClient3.s_dfmt.format(payDate));
		}
		
		if (writeOffs!=null) {
			pmt.setWriteOffs(writeOffs);
		}
		
		// Set mode of payment
		if (modeOfPayment!=null) {
			pmt.setModeOfPayment(modeOfPayment.getCode());
			pmt.setModeOfPaymentAccount(Integer.parseInt(modeOfPayment.getAccountNumber()));
		}
		pmt.setAmount(amount);
		// Make sure the payment isn't empty / zero
		if (amount==0d && (writeOffs==null || writeOffs.getWriteOff()==null || writeOffs.getWriteOff().isEmpty())) {
			logger.info("Payment for invoice " + invoice.getDocumentNumber() + " : " + invoice.getCustomerName() + " was empty.");
			return null;
		}
		
		pmt = setCustomerPayment(pmt);
		
		// Book the payment directly if account and mode of payment is set.
		if (bookkeepPayment && pmt!=null && pmt.getModeOfPayment()!=null && pmt.getModeOfPaymentAccount()!=null && pmt.getModeOfPaymentAccount()>0) {
			performAction(true, "invoicepayment", Integer.toString(pmt.getNumber()), FortnoxConstants.ACTION_INVOICE_BOOKKEEP);
		}
		
		return pmt;
		
	}
	
	/**
	 * Gets an invoice with specific invoice number
	 * 
	 * @param invoiceNo			Fortnox Invoice Number
	 * @return					The invoice, null if it doesn't exist.
	 * @throws Exception		If something fails
	 */
	public org.notima.api.fortnox.entities3.Invoice getInvoice(String invoiceNo) throws Exception { 
		
		org.notima.api.fortnox.entities3.Invoice c = new org.notima.api.fortnox.entities3.Invoice();
		// Create request
		String getStr = URLEncoder.encode(invoiceNo, "UTF-8");
		StringBuffer result = callFortnox("/invoices/" + getStr, null, null);
		
		ErrorInformation e = checkIfError(result);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = (org.notima.api.fortnox.entities3.Invoice)JAXB.unmarshal(in, Invoice.class); //NOI18N
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_INVOICE.equals(e.getCode())) {
				return null;
			}
			throw new FortnoxException(e);
		}
		
	}
	
	/**
	 * Gets an invoice with specific invoice number
	 * 
	 * @param invoiceNo			Fortnox Invoice Number
	 * @return					The invoice, null if it doesn't exist.
	 * @throws Exception		If something fails
	 */
	public org.notima.api.fortnox.entities3.SupplierInvoice getSupplierInvoice(String invoiceNo) throws Exception { 
		
		org.notima.api.fortnox.entities3.SupplierInvoice c = new org.notima.api.fortnox.entities3.SupplierInvoice();
		// Create request
		String getStr = URLEncoder.encode(invoiceNo, "UTF-8");
		StringBuffer result = callFortnox("/supplierinvoices/" + getStr, null, null);
		
		ErrorInformation e = checkIfError(result);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = (org.notima.api.fortnox.entities3.SupplierInvoice)JAXB.unmarshal(in, SupplierInvoice.class); //NOI18N
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_INVOICE.equals(e.getCode())) {
				return null;
			}
			throw new FortnoxException(e);
		}
		
	}
	
	

	/**
	 * Creates or updates a supplier invoice. Fields Fortnox sets (booked, balance, voucher) are
	 * not sent.
	 *
	 * @param invoice			The invoice. To update, it has the given number (Fortnox's number of it).
	 * @param createNew			True to create it; false to update it.
	 * @return					The invoice as Fortnox has it, with the given number.
	 * @throws Exception		If something goes wrong, ie the invoice is booked and can't be changed.
	 */
	public SupplierInvoice setSupplierInvoice(SupplierInvoice invoice, boolean createNew) throws Exception {
		String givenNumber = invoice.getGivenNumber()!=null ? invoice.getGivenNumber().trim() : null;
		if (!createNew && (givenNumber==null || givenNumber.isEmpty())) {
			throw new IllegalArgumentException("The supplier invoice has no given number");
		}
		invoice.setGivenNumber(null);
		invoice.setBooked(null);
		invoice.setBalance(null);
		invoice.setCancelled(null);
		invoice.setVoucherNumber(null);
		invoice.setVoucherSeries(null);
		invoice.setVoucherYear(null);
		invoice.setUrl(null);
		StringWriter result = new StringWriter();
		JAXB.marshal(invoice, result);
		StringBuffer output = createNew
				? callFortnox("/supplierinvoices", null, result.getBuffer(), null, null)
				: callFortnox("/supplierinvoices/" + URLEncoder.encode(givenNumber, "UTF-8"), null, result.getBuffer(), null, "put");
		ErrorInformation e = checkIfError(output);
		if (e!=null) {
			logger.error(result.toString() + " : " + e.getMessage());
			throw new FortnoxException(e);
		}
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
		return JAXB.unmarshal(in, SupplierInvoice.class);
	}

	/**
	 * Cancels an customer invoice with specific invoice number
	 * 
	 * @param invoiceNo			Fortnox Invoice Number
	 * @return					The invoice, null if it doesn't exist.
	 * @throws Exception		If something fails
	 */
	public org.notima.api.fortnox.entities3.Invoice cancelInvoice(String invoiceNo) throws Exception { 
		
		org.notima.api.fortnox.entities3.Invoice c = new org.notima.api.fortnox.entities3.Invoice();
		// Create request
		String getStr = URLEncoder.encode(invoiceNo, "UTF-8");
		StringBuffer result = putFortnox("/invoices/" + getStr + "/cancel", null);
		
		ErrorInformation e = checkIfError(result);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = (org.notima.api.fortnox.entities3.Invoice)JAXB.unmarshal(in, Invoice.class); //NOI18N
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_INVOICE.equals(e.getCode())) {
				return null;
			}
			throw new FortnoxException(e);
		}
		
	}


	
	/**
	 * Read all financial years
	 * 
	 * @return				All customers.
	 * @throws Exception	If something goes wrong.
	 */
	public FinancialYears getFinancialYears() throws Exception {
		
		FinancialYears r = getFinancialYears(0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			FinancialYears subset = getFinancialYears(currentPage+1);
			r.getFinancialYearSubset().addAll(subset.getFinancialYearSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}
	
	/**
	 * A page of customers.
	 * 
	 * @param page			The page
	 * @return				A page of customers.
	 * @throws Exception	If something goes wrong.
	 */
	public FinancialYears getFinancialYears(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/financialyears/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		FinancialYears r = new FinancialYears();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	
	/**
	 * Gets financial year for given date. 
	 * 
	 * @param forDate		If null, current date is used.
	 * @return				The financial year details for the given date.
	 * @throws Exception	If something fails.
	 */
	public FinancialYearSubset getFinancialYear(Date forDate) throws Exception {
		
		FinancialYearSubset result = null;
		
		if (forDate==null) {
			// Use current time
			forDate = Calendar.getInstance().getTime();
		}
		
		String getStr = "?date=" + URLEncoder.encode(s_dfmt.format(forDate), "UTF-8");
		StringBuffer out = callFortnox("/financialyears/", getStr, null);
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        FinancialYears list = (org.notima.api.fortnox.entities3.FinancialYears)JAXB.unmarshal(in, FinancialYears.class); //NOI18N

	        if (list.getTotalResources()<1) {
	        	throw new Exception("No fiscal year for " + forDate);
	        }
	        result = list.getFinancialYearSubset().get(0);
	        
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	/**
	 * Gets a voucher.
	 * 
	 * @param yearId				The id of the fiscal year
	 * @param series				Voucher series
	 * @param voucherNumber			Number
	 * @return						The voucher
	 * @throws Exception			If something fails
	 * @throws FortnoxException		If Fortnox returns an error
	 */
	public Voucher getVoucher(int yearId, String series, int voucherNumber) throws Exception, FortnoxException {

		Voucher result = null;
		String getStr = URLEncoder.encode(series,"UTF-8") + "/" + voucherNumber + "?financialyear=" + yearId;
		StringBuffer out = callFortnox("/vouchers/", getStr, null);
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.Voucher)JAXB.unmarshal(in, Voucher.class); //NOI18N
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	
	/**
	 * Gets all voucher series collection pages
	 * 
	 * @param 	yearId	The year id to use.	
	 * @param	series	The series to return.
	 * @return		All voucher series collections
	 * @throws Exception	If something goes wrong.
	 */
	public Vouchers getVouchers(Integer yearId, String series) throws Exception {

		Vouchers r = getVouchers(yearId, series, 0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			Vouchers subset = getVouchers(yearId, series, currentPage+1);
			r.getVoucherSubset().addAll(subset.getVoucherSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}
	
	
	/**
	 * Gets a page of VoucherSeriesCollection
	 *  
	 * @param	yearId			The yearId to use.	
	 * @param	series	The series to return. 
	 * @param 	page			The page to get
	 * @return	A VoucherSeriesCollection struct containing a list of VoucherSeriesSubset
	 * @throws Exception	if something fails
	 */
	public Vouchers getVouchers(Integer yearId, String series, int page) throws Exception {
		// Create request
		String param = page > 1 ? "page=" + page : "";
		if (yearId!=null && yearId!=0) {
			if (param.length()>0) {
				param += "&";
			}
			param += "financialyear=" + yearId;
		}
		StringBuffer result = callFortnox("/vouchers/" +(series!=null ? "sublist/" + series : "") , (param.length()>0 ? "?" + param : null), null);
		ErrorInformation e = checkIfError(result);
		Vouchers r = new Vouchers();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	

	/**
	 * Returns an account map for a given date.
	 * This map is excellent to check if a given accounts exists and is active before trying to post to
	 * it.
	 * 
	 * @param  acctDate		If null, current date is used.
	 * @return	A map of account subsets.
	 * @throws Exception If something goes wrong.
	 */
	public Map<String, AccountSubset> getAccountMap(Date acctDate) throws Exception {
		
		Map<String, AccountSubset> acctMap = new TreeMap<String, AccountSubset>();
		
		FinancialYearSubset fy = getFinancialYear(acctDate);
		Accounts accounts = getAccounts(fy.getId());
		
		for (AccountSubset a : accounts.getAccountSubset()) {
			acctMap.put(a.getNumber().toString(), a);
		}
		
		return acctMap;
		
	}
	
	
	/**
	 * Returns all accounts for a given year id
	 * 
	 * @param yearId			The id of the year.
	 * @return					The chart of accounts for the given year.
	 * @throws Exception		If something goes wrong.
	 */
	public Accounts getAccounts(int yearId) throws Exception {
		
		Accounts r = getAccounts(yearId, 0);
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			Accounts subset = getAccounts(yearId, currentPage+1);
			r.getAccountSubset().addAll(subset.getAccountSubset());
			currentPage = subset.getCurrentPage();
		}
		
		return r;
	}
	
	/**
	 * Reads accounts on page
	 * 
	 * @param yearId			The year for the chart of accounts.
	 * @param page				The page.
	 * @return					Accounts.
	 * @throws Exception		If something goes wrong.
	 */
	public Accounts getAccounts(int yearId, int page) throws Exception {

		Accounts result = null;
		
		String getStr = "?financialyear=" + yearId + (page>1 ? ("&page=" + page) : "");
		StringBuffer out = callFortnox("/accounts", getStr, null);
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.Accounts)JAXB.unmarshal(in, Accounts.class); //NOI18N
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}
		
	}

	public void setRedirectUri(String uri) {
		m_redirectUri = uri;
	}
	
	public String getRedirectUri() {
		return m_redirectUri;
	}

	/**
	 * Reads a specific account.
	 * 
	 * @param yearId			The year for the chart of accounts.
	 * @param accountNo			The account number
	 * @return					An account record.
	 * @throws Exception		If something goes wrong.
	 */
	public Account getAccount(int yearId, int accountNo) throws Exception {

		Account result = null;
		
		String getStr = accountNo + (yearId!=0 ? "?financialyear=" + yearId : "");
		StringBuffer out = callFortnox("/accounts/", getStr, null);
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.Account)JAXB.unmarshal(in, Account.class); //NOI18N
	        return(result); 
		} else {
			if (FortnoxConstants.ERROR_ACCOUNT_NOT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}
		
	}

	/**
	 * Updates a predefined account for a client.
	 * 
	 * @param name				The predefined name
	 * @param accountNo			The account no to be predefined.
	 * @return					The updated predefined account.
	 * @throws Exception
	 */
	public PreDefinedAccount updatePreDefinedAccount(String name, Integer accountNo) throws Exception {
		PreDefinedAccount result = null;
		PreDefinedAccount pda = new PreDefinedAccount();
		pda.setAccount(accountNo);
		
		StringWriter xml = new StringWriter();
		JAXB.marshal(pda, xml);
		
		StringBuffer out = null;
		
		out = putFortnox("/predefinedaccounts/" + name, xml.getBuffer());
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.PreDefinedAccount)JAXB.unmarshal(in, PreDefinedAccount.class); //NOI18N
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}		
		
	}
	
	/**
	 * Updates given account.
	 * 
	 * @param yearId			The year id to use for the chart of the accounts.
	 * @param account			The account structure.
	 * @return					The updated account structure.
	 * @throws Exception		If something goes wrong.
	 */
	public Account updateAccount(int yearId, Account account) throws Exception {
		
		Account result = null;
		
		String putStr = account.getNumber() + (yearId!=0 ? "?financialyear=" + yearId : "");
		
		StringWriter xml = new StringWriter();
        JAXB.marshal(account, xml);
        
		StringBuffer out = null;
		
		if (account.getUrl()!=null) {
			out = putFortnox("/accounts/" + putStr, xml.getBuffer());
		} else {
			out = postFortnox("/accounts" + (yearId!=0 ? "?financialyear=" + yearId : ""), xml.getBuffer());
		}
		ErrorInformation e = checkIfError(out);

		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.Account)JAXB.unmarshal(in, Account.class); //NOI18N
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	
	

	/**
	 * Creates or updates an account in the chart of accounts of a financial year.
	 *
	 * @param yearId			The id of the financial year, or 0 for the current one.
	 * @param account			The account. Fields left null are not sent, so they're left as
	 * 							they are when updating.
	 * @param createNew			True to create (POST), false to update the account with the
	 * 							account's number (PUT).
	 * @return					The account, as Fortnox has it now.
	 * @throws Exception		If something goes wrong.
	 */
	public Account setAccount(int yearId, Account account, boolean createNew) throws Exception {

		if (account == null || account.getNumber() == null) throw new IllegalArgumentException("The account has no number");
		String year = yearId != 0 ? "?financialyear=" + yearId : "";
		Account body = account;
		if (account.getUrl() != null) {
			// The url is an attribute of what Fortnox returns, not to be sent back
			body = new Account();
			body.setNumber(account.getNumber());
			body.setDescription(account.getDescription());
			body.setActive(account.getActive());
			body.setSRU(account.getSRU());
			body.setVATCode(account.getVATCode());
			body.setCostCenter(account.getCostCenter());
			body.setCostCenterSettings(account.getCostCenterSettings());
			body.setProject(account.getProject());
			body.setProjectSettings(account.getProjectSettings());
			body.setTransactionInformation(account.getTransactionInformation());
			body.setTransactionInformationSettings(account.getTransactionInformationSettings());
			body.setBalanceBroughtForward(account.getBalanceBroughtForward());
		}

		StringWriter xml = new StringWriter();
		JAXB.marshal(body, xml);

		StringBuffer out = createNew
				? postFortnox("/accounts" + year, xml.getBuffer())
				: putFortnox("/accounts/" + account.getNumber() + year, xml.getBuffer());

		ErrorInformation e = checkIfError(out);
		if (e == null) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
			return JAXB.unmarshal(in, Account.class);
		} else {
			throw new FortnoxException(e);
		}

	}

	/**
	 * Return preDefinedAccount with specific name.
	 * 
	 * @param pname			The name of the predefined account.
	 * @return				The predefined account itself.
	 * @throws Exception	If something goes wrong.
	 */
	public PreDefinedAccount getPreDefinedAccount(String pname) throws Exception {

		if (pname==null) return null;
		
		PreDefinedAccount result = null;
		String getStr = pname.toUpperCase();
		StringBuffer out = callFortnox("/predefinedaccounts/", getStr, null);
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.PreDefinedAccount)JAXB.unmarshal(in, PreDefinedAccount.class); //NOI18N
	        return(result); 
		} else {
			e.appendMessage("Predefined account name " + pname);
			throw new FortnoxException(e);
		}
		
	}
	
	
	/**
	 * Returns all predefined accounts
	 * 
	 * @return				Predefined accounts (if on many pages, they are concatinated).
	 * @throws Exception	If something goes wrong.
	 */
	public PreDefinedAccounts getPreDefinedAccounts() throws Exception {
		
		PreDefinedAccounts r = getPreDefinedAccounts(0);
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			PreDefinedAccounts subset = getPreDefinedAccounts(currentPage+1);
			r.getPreDefinedAccountSubset().addAll(subset.getPreDefinedAccountSubset());
			currentPage = subset.getCurrentPage();
		}
		
		return r;
	}
	

	/**
	 * 
	 * @return	Returns all predefined accounts as an easy to access map.
	 * @throws Exception		If something goes wrong.
	 */
	public Map<String,PreDefinedAccountSubset> getPredefinedAccountMap() throws Exception {
		
		Map<String,PreDefinedAccountSubset> result = new TreeMap<String,PreDefinedAccountSubset>();
		PreDefinedAccounts pdas = getPreDefinedAccounts();
		List<PreDefinedAccountSubset> pdaList = pdas.getPreDefinedAccountSubset();
		for (PreDefinedAccountSubset ps : pdaList) {
			result.put(ps.getName(), ps);
		}
		return result;
	}
	
	/**
	 * Reads predefined accounts on page. The predefined accounts are defined in
	 * various settings in Fortnox.
	 * 
	 * @param page			The page
	 * @return				A page of predefined accounts.
	 * @throws Exception	If something goes wrong.
	 */
	public PreDefinedAccounts getPreDefinedAccounts(int page) throws Exception {

		PreDefinedAccounts result = null;
		
		String getStr = (page>1 ? ("?page=" + page) : "");
		StringBuffer out = callFortnox("/predefinedaccounts", getStr, null);
		
		ErrorInformation e = checkIfError(out);
		
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(out.toString().getBytes()), "UTF-8"));
	        result = (org.notima.api.fortnox.entities3.PreDefinedAccounts)JAXB.unmarshal(in, PreDefinedAccounts.class); //NOI18N
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}
		
	}

	/**
	 * Return default revenue account map for given accounting date.
	 * Null as acctDate will return today.
	 * 
	 * @param 				acctDate	The date we want to use to determine the accounts (ie Fiscal Year).
	 * @return				A map of revenue accounts.
	 * @throws Exception	If something goes wrong.
	 */
	public Map<String, VatInfo> getRevenueAccountMap(Date acctDate) throws Exception {

		return vatManager.getRevenueAccountMap(acctDate);
		
	}
	
	/**
	 * Gets default revenue account map for supplied fiscal year.
	 * 
	 * The predefined accounts are checked first. Second the chart of accounts
	 * is looked through to find the first available accounts with VAT-codes for
	 * revenue.
	 * 
	 * @see	getPreDefinedAccount
	 * 
	 * @param 		year		The year to use for COA.
	 * @return					A map of revenue accounts. The key is the predefined account.
	 * 							If Easy VAT is enabled, remaps to old VAT predefined accounts are
	 * 							made for backwards compatibility.
	 * @throws Exception 		If something goes wrong.
	 */
	public Map<String, VatInfo> getRevenueAccountMap(int year) throws Exception {
		
		return vatManager.getRevenueAccountMap(year);
		
	}
	
	
	/**
	 * General action call.
	 * 
	 * @param put				Use put for the action (instead of get)
	 * @param document			The document type on which to perform the action (invoice, order, invoicepayment) 
	 * @param documentNo		The document number.
	 * @param action			The action to perform.
	 * @return					The result of the action.
	 * @throws Exception		If something goes wrong.
	 */
	public String performAction(boolean put, String document, String documentNo, String action) throws Exception, FortnoxException {
		
		if (!document.endsWith("s"))
			document += "s";
		String getStr = URLEncoder.encode(documentNo, "UTF-8");
		String url = "/" + document + "/" + getStr + "/" + action;
		StringBuffer result = put ? 
				putFortnox(url, null)
				:
				getFortnox(url, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			return result.toString();
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	/**
	 * Performs action on invoice
	 * 
	 * @param invoiceNo			The invoice on which the action should be performed.
	 * @param action			The action.
	 * @return					The result of the action.
	 * @throws Exception		If something goes wrong.
	 */
	public String invoiceGetAction(String invoiceNo, String action) throws Exception {

		return performAction(false,"invoice", invoiceNo, action);
		
	}

	public Order orderPutAction(String orderNo, String action) throws Exception {
		
		String result = performAction(true, "orders", orderNo, action);

		ErrorInformation e = checkIfError(new StringBuffer(result));
		Order r = new Order();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in, r.getClass());
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}

	}

	/**
	 * Creates or updates an order. If the order has a document number it is updated,
	 * otherwise a new order is created.
	 *
	 * Read only fields (totals, calculated values etc.) must be null, set only
	 * what should be written.
	 *
	 * @param order				The order to save.
	 * @return					The order as saved by Fortnox.
	 * @throws Exception		If something goes wrong.
	 */
	public Order setOrder(Order order) throws Exception {

		StringWriter result = new StringWriter();
		String orderDocumentNo = order.getDocumentNumber()!=null ? order.getDocumentNumber().trim() : null;

		if (order.getOrderRows()!=null && order.getOrderRows().getOrderRow()!=null) {
			for (OrderRow r : order.getOrderRows().getOrderRow()) {
				r.setTotal(null);
				if (r.getDescription()!=null) {
					r.setDescription(r.getDescription().replace('|', ';'));
					r.setDescription(r.getDescription().substring(0, Math.min(r.getDescription().length(), 50)));
					r.setDescription(FortnoxUtil.removeNonAllowedCharacters(r.getDescription()));
				}
				if (!useArticles) {
					r.setArticleNumber(null);
				}
			}
		}

		JAXB.marshal(order, result);

		StringBuffer output = callFortnox("/orders" +
				(orderDocumentNo!=null && orderDocumentNo.length()>0 ? "/" + orderDocumentNo : ""),
				null,
				result.getBuffer(),
				null,
				(orderDocumentNo!=null && orderDocumentNo.length()>0 ? "put" : null)
				);

		ErrorInformation e = checkIfError(output);
		if (e!=null) {
			logger.error(result.toString() + " : " + e.getMessage());
			throw new FortnoxException(e);
		}

		Order out = null;
		if (output!=null && output.length()>0) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
			out = JAXB.unmarshal(in, Order.class);
		}
		return out;
	}

	/**
	 * Returns the orders having the given external invoice reference 1.
	 * The result is verified on the client side so that only exact matches
	 * are returned.
	 *
	 * @param reference			The reference to look for.
	 * @return					Matching orders. An empty list if none is found.
	 * @throws Exception		If something goes wrong.
	 */
	public List<OrderSubset> getOrdersByExternalInvoiceReference1(String reference) throws Exception {

		List<OrderSubset> matches = new ArrayList<OrderSubset>();
		if (reference==null || reference.trim().length()==0)
			return matches;

		String query = "externalinvoicereference1=" + URLEncoder.encode(reference.trim(), "UTF-8");
		StringBuffer result = callFortnox("/orders/?" + query, null, null);
		ErrorInformation e = checkIfError(result);
		if (e!=null) {
			throw new FortnoxException(e);
		}
		BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
		Orders r = JAXB.unmarshal(in, Orders.class);
		if (r!=null && r.getOrderSubset()!=null) {
			for (OrderSubset os : r.getOrderSubset()) {
				if (reference.trim().equals(os.getExternalInvoiceReference1())) {
					matches.add(os);
				}
			}
		}
		return matches;
	}

	/**
	 * Returns the first customer with the given e-mail address.
	 *
	 * @param email				The e-mail address.
	 * @return					The customer or null if not found.
	 * @throws Exception		If something goes wrong.
	 */
	public Customer getCustomerByEmail(String email) throws Exception {

		if (email==null || email.trim().length()==0)
			return null;

		Customers customers = getCustomers("email=" + URLEncoder.encode(email.trim(), "UTF-8"), 0);
		if (customers==null || customers.getCustomerSubset()==null)
			return null;
		for (CustomerSubset cs : customers.getCustomerSubset()) {
			if (cs.getEmail()!=null && email.trim().equalsIgnoreCase(cs.getEmail().trim())) {
				return getCustomerByCustNo(cs.getCustomerNumber());
			}
		}
		return null;
	}

	/**
	 * Return customer invoices with the given filter.
	 * 
	 * @param filter			The filter to use.
	 * @return					A list of invoices. If many pages, the result is concatenated.
	 * @throws Exception		If something goes wrong.
	 */
	public Invoices getInvoices(String filter) throws Exception {
		
		Invoices r = getInvoices(filter, 0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			Invoices subset = getInvoices(filter, currentPage+1);
			r.getInvoiceSubset().addAll(subset.getInvoiceSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}
	
	/**
	 * Returns a page of invoices with given filter(s) applied.
	 * 
	 * @param filter		Filter
	 * @param page			The page of the result set
	 * @return				A page 
	 * @throws Exception	If something goes wrong.
	 */
	public Invoices getInvoices(String filter, int page) throws Exception {
		// Include the filter word if the filter is not a global search (containing key/values)
		String filterWord = filter!=null && filter.contains("=") ? "" : "filter=";
		
		// Create request
		StringBuffer result = callFortnox("/invoices/" + (filter!=null&&filter.trim().length()>0 ? "?" + filterWord + filter.trim() : "") , (page>1 ? ((filter!=null&&filter.trim().length()>0 ? "&" : "?") + "page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		Invoices r = new Invoices();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in, r.getClass());
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	/**
	 * Return customer invoices with the given filter.
	 * 
	 * @param filter			The filter to use.
	 * @return					A list of invoices. If many pages, the result is concatenated.
	 * @throws Exception		If something goes wrong.
	 */
	public SupplierInvoices getSupplierInvoices(String filter) throws Exception {
		
		SupplierInvoices r = getSupplierInvoices(filter, 0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			SupplierInvoices subset = getSupplierInvoices(filter, currentPage+1);
			r.getSupplierInvoiceSubset().addAll(subset.getSupplierInvoiceSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}
	
	
	/**
	 * Returns a page of invoices with given filter(s) applied.
	 * 
	 * @param filter		Filter
	 * @param page			The page of the result set
	 * @return				A page 
	 * @throws Exception	If something goes wrong.
	 */
	public SupplierInvoices getSupplierInvoices(String filter, int page) throws Exception {
		// Include the filter word if the filter is not a global search (containing key/values)
		String filterWord = filter!=null && filter.contains("=") ? "" : "filter=";
		
		// Create request
		StringBuffer result = callFortnox("/supplierinvoices/" + (filter!=null&&filter.trim().length()>0 ? "?" + filterWord + filter.trim() : "") , (page>1 ? ((filter!=null&&filter.trim().length()>0 ? "&" : "?") + "page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		SupplierInvoices r = new SupplierInvoices();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in, r.getClass());
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	

	/**
	 * Read all customers.
	 * 
	 * @return				All customers.
	 * @throws Exception	If something goes wrong.
	 */
	public Customers getCustomers() throws Exception {
		return getCustomers(null);
	}

	public Customers getCustomersActiveOnly() throws Exception {
		return getCustomers("filter=active");
	}
	
	/**
	 * Read all customers with given filter(s) applied.
	 *
	 * @param filter		The filter.
	 * @return				All customers.
	 * @throws Exception	If something goes wrong.
	 */
	public Customers getCustomers(String filter) throws Exception {
		
		Customers r = getCustomers(filter, 0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		boolean manyCustomers = totalPages > 10;
		if (manyCustomers) {
			logger.info("Reading " + totalPages + " pages of customers for " + getTenantOrgNo());
		}
		while (currentPage<totalPages) {
			Customers subset = getCustomers(filter, currentPage+1);
			if (subset!=null && subset.getCustomerSubset()!=null) {
				r.getCustomerSubset().addAll(subset.getCustomerSubset());
				currentPage = subset.getCurrentPage();
				if (manyCustomers) {
					if (currentPage % 10 == 0) {
						logger.info("Reading customer page " + currentPage + " of " + totalPages + " for " + getTenantOrgNo());
					}
				}
			} else {
				currentPage++;
			}
		}

		return r;
		
	}
	
	/**
	 * A page of customers.
	 * 
	 * @param page			The page.
	 * @return				A page of customers.
	 * @throws Exception	If something goes wrong.
	 */
	public Customers getCustomers(int page) throws Exception {
		return getCustomers(null, page);
	}

	/**
	 * A page of customers with given filter(s) applied.
	 *
	 * @param filter		The filter.
	 * @param page			The page.
	 * @return				A page of customers.
	 * @throws Exception	If something goes wrong.
	 */
	public Customers getCustomers(String filter, int page) throws Exception {
		// Include the filter word if the filter is not a global search (containing key/values)
		String filterWord = filter!=null && filter.contains("=") ? "" : "filter=";

		// Create request
		StringBuffer result = callFortnox("/customers/" + (filter!=null&&filter.trim().length()>0 ? "?" + filterWord + filter.trim() : "") , (page>1 ? ((filter!=null&&filter.trim().length()>0 ? "&" : "?") + "page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		Customers r = new Customers();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	/**
	 * Read all invoice payments (non-completed)
	 * 
	 * @return				All open payments
	 * @throws Exception	If something goes wrong.
	 */
	public InvoicePayments getInvoicePayments() throws Exception {
		
		InvoicePayments r = getInvoicePayments(0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			InvoicePayments subset = getInvoicePayments(currentPage+1);
			r.getInvoicePaymentSubset().addAll(subset.getInvoicePaymentSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}
	
	/**
	 * A page of invoice payments.
	 * 
	 * @param page			The page
	 * @return				A page of invoice payments.
	 * @throws Exception	If something goes wrong.
	 */
	public InvoicePayments getInvoicePayments(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/invoicepayments/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		InvoicePayments r = new InvoicePayments();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Get an invoice payment
	 * 
	 * @param paymentNo			The invoice payment id
	 * @return					The invoice payment
	 * @throws Exception	If something goes wrong.
	 */
	public InvoicePayment getInvoicePayment(Integer paymentNo) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/invoicepayments/" + paymentNo, null, null);
		ErrorInformation e = checkIfError(result);
		InvoicePayment r = new InvoicePayment();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	
	/**
	 * Deletes an invoice payment.
	 * 
	 * @param paymentNo			The payment to delete
	 * @throws Exception		If something goes wrong.
	 */
	public void deleteInvoicePayment(Integer paymentNo) throws Exception {
		
		StringBuffer result = deleteFortnox("/invoicepayments/" + paymentNo.toString(), null);
		logger.info("Payment " + paymentNo + " deleted: " + result!=null ? result.toString() : "");
		
	}
	
	/**
	 * Deletes a voucher
	 * 
	 * @param yearId			The year id
	 * @param series			The voucher series
	 * @param voucherNo			The voucher number
	 * @throws Exception		If something goes wrong.
	 */
	public void deleteVoucher(int yearId, String series, int voucherNo) throws Exception {
		
		String deleteStr = URLEncoder.encode(series,"UTF-8") + "/" + voucherNo + "?financialyear=" + yearId;
		
		StringBuffer result = deleteFortnox("/vouchers/" + deleteStr, null);
		logger.info("Voucher " + series + voucherNo + " deleted: " + result!=null ? result.toString() : "");
		
	}
	
	
	/**
	 * Returns a specific mode of payment.
	 * 
	 * @param mode		The string representation of the mode of payment.
	 * @return			A mode of payment subset if it exists. Otherwise null
	 * @throws Exception If something goes wrong.
	 */
	public ModeOfPaymentSubset getModeOfPayment(String mode) throws Exception {

		if (mode==null) return null;
		
		ModesOfPayments modes = getModesOfPayments();
		if (modes==null || modes.getModeOfPaymentSubset()==null)
			return null;
		
		ModeOfPaymentSubset result = null;
		
		for (ModeOfPaymentSubset m : modes.getModeOfPaymentSubset()) {
			if (mode.equalsIgnoreCase(m.getCode())) {
				result = m;
				break;
			}
		}
		
		return result;
	}

	/**
	 * Sets a mode of payment. Creates it if it doesn't exist.
	 * 
	 * @param mp			The mode of payment
	 * @return				The created / updated mode of payment.
	 * @throws Exception	If something goes wrong.
	 */
	public ModeOfPayment setModeOfPayment(ModeOfPayment mp) throws Exception {
		
		if (mp==null) return null;

		boolean createNew = mp.getUrl()==null;
		
		StringWriter result = new StringWriter();
		JAXB.marshal(mp, result);
        
        StringBuffer output = callFortnox("/modesofpayments" + 
        		(!createNew ? "/" + mp.getCode() : "")
        		, null,
        		result.getBuffer(),
        		null, // Headers
        		(!createNew ? "put" : null));
        
        ErrorInformation e = checkIfError(output);

        ModeOfPayment c = new ModeOfPayment();
        
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			throw new FortnoxException(e);
		}
		
	}

	/**
	 * Gets all cost-centers
	 * 
	 * @return		All Cost centers
	 * @throws Exception	If something goes wrong.
	 */
	public CostCenters getCostCenters() throws Exception {

		CostCenters r = getCostCenters(0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			CostCenters subset = getCostCenters(currentPage+1);
			r.getCostCenterSubset().addAll(subset.getCostCenterSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}
	
	/**
	 * Gets a page of cost centers
	 *  
	 * @param page			The page to get
	 * @return	A CostCenters struct containing a list of CostCenterSubset
	 * @throws Exception	if something fails
	 */
	public CostCenters getCostCenters(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/costcenters/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		CostCenters r = new CostCenters();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	

	/**
	 * Sets a cost center. Creates it if it doesn't exist.
	 * 
	 * @param cc			The cost center
	 * @return				The created / updated cost center.
	 * @throws Exception	If something goes wrong.
	 */
	public CostCenter setCostCenter(CostCenter cc) throws Exception {
		
		if (cc==null) return null;

		boolean createNew = cc.getUrl()==null;
		
		StringWriter result = new StringWriter();
		JAXB.marshal(cc, result);
        
        StringBuffer output = callFortnox("/costcenters" + 
        		(!createNew ? "/" + cc.getCode() : "")
        		, null,
        		result.getBuffer(),
        		null, // Headers
        		(!createNew ? "put" : null));
        
        ErrorInformation e = checkIfError(output);

        CostCenter c = new CostCenter();
        
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	
	
	/**
	 * Gets all modes of payments
	 * 
	 * @return		All modes of payments
	 * @throws Exception	If something goes wrong.
	 */
	public ModesOfPayments getModesOfPayments() throws Exception {

		ModesOfPayments r = getModesOfPayments(0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			ModesOfPayments subset = getModesOfPayments(currentPage+1);
			r.getModeOfPaymentSubset().addAll(subset.getModeOfPaymentSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}
	
	/**
	 * Gets a page modes of payments
	 *  
	 * @param page			The page to get
	 * @return	A ModesOfPayments struct containing a list of ModeOfPaymentSubset
	 * @throws Exception	if something fails
	 */
	public ModesOfPayments getModesOfPayments(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/modesofpayments/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		ModesOfPayments r = new ModesOfPayments();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	
	/**
	 * Sets a voucher series. Creates it if it doesn't exist.
	 * 
	 * @param vs			The voucher series
	 * @param yearId		The yearId that the series should belong to. Null will be default year.
	 * @return				The created / updated voucher series.
	 * @throws Exception	If something goes wrong.
	 */
	public VoucherSeries setVoucherSeries(VoucherSeries vs, Integer yearId) throws Exception {
		
		if (vs==null) return null;

		boolean createNew = vs.getUrl()==null;
		
		StringWriter result = new StringWriter();
		JAXB.marshal(vs, result);
        
        StringBuffer output = callFortnox("/voucherseries" + 
        		(!createNew ? "/" + vs.getCode() : "") + (yearId!=null && yearId!=0 ? "?financialyear=" + yearId : "")
        		, null,
        		result.getBuffer(),
        		null, // Headers
        		(!createNew ? "put" : null));
        
        ErrorInformation e = checkIfError(output);

        VoucherSeries c = new VoucherSeries();
        
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	
	/**
	 * Returns a specific voucher series
	 * 
	 * @param code		The string representation of the voucher series
	 * @param yearId	The year id to use for fetching the voucher series.
	 * @return			A voucher series subset if it exists. Otherwise null
	 * @throws Exception If something goes wrong.
	 */
	public VoucherSeriesSubset getVoucherSeries(String code, Integer yearId) throws Exception {

		if (code==null) return null;
		
		VoucherSeriesCollection series = getVoucherSeriesCollection(yearId);
		if (series==null || series.getVoucherSeriesSubset()==null)
			return null;
		
		VoucherSeriesSubset result = null;
		
		for (VoucherSeriesSubset m : series.getVoucherSeriesSubset()) {
			if (code.equalsIgnoreCase(m.getCode())) {
				result = m;
				break;
			}
		}
		
		return result;
	}
	
	/**
	 * Gets all voucher series collection pages
	 * 
	 * @param 	yearId	The year id to use.	
	 * @return		All voucher series collections
	 * @throws Exception	If something goes wrong.
	 */
	public VoucherSeriesCollection getVoucherSeriesCollection(Integer yearId) throws Exception {

		VoucherSeriesCollection r = getVoucherSeriesCollection(yearId, 0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			VoucherSeriesCollection subset = getVoucherSeriesCollection(yearId, currentPage+1);
			r.getVoucherSeriesSubset().addAll(subset.getVoucherSeriesSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}
	
	
	/**
	 * Gets a page of VoucherSeriesCollection
	 *  
	 * @param	yearId			The yearId to use.	
	 * @param 	page			The page to get
	 * @return	A VoucherSeriesCollection struct containing a list of VoucherSeriesSubset
	 * @throws Exception	if something fails
	 */
	public VoucherSeriesCollection getVoucherSeriesCollection(Integer yearId, int page) throws Exception {
		// Create request
		String param = page > 1 ? "page=" + page : "";
		if (yearId!=null && yearId!=0) {
			if (param.length()>0) {
				param += "&";
			}
			param += "financialyear=" + yearId;
		}
		StringBuffer result = callFortnox("/voucherseries/", (param.length()>0 ? "?" + param : null), null);
		ErrorInformation e = checkIfError(result);
		VoucherSeriesCollection r = new VoucherSeriesCollection();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	
	
	
	/**
	 * Read all suppliers
	 * 
	 * @return		A suppliers struct containing a list of SupplierSubset
	 * @throws Exception	if something fails
	 */
	public Suppliers getSuppliers() throws Exception {
		
		Suppliers r = getSuppliers(0);
		
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			// Pause not to exceed call limit
			Thread.sleep(100);
			Suppliers subset = getSuppliers(currentPage+1);
			r.getSupplierSubset().addAll(subset.getSupplierSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
		
	}

	/**
	 * Gets a page of suppliers.
	 *  
	 * @param page			The page to get
	 * @return	A suppliers struct containing a list of SupplierSubset
	 * @throws Exception	if something fails
	 */
	public Suppliers getSuppliers(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/suppliers/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		Suppliers r = new Suppliers();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
	        return(r);
	        
		} else {
			throw new FortnoxException(e);
		}
	}
	

	/**
	 * Reads all suppliers matching a filter, ie {@link #lastModifiedFilter}.
	 *
	 * @param filter		The filter (key=value), or null for all.
	 * @return				The suppliers.
	 * @throws Exception	If something fails.
	 */
	public Suppliers getSuppliers(String filter) throws Exception {
		Suppliers r = getSuppliers(filter, 0);
		int currentPage = 1;
		int totalPages = r.getTotalPages()!=null ? r.getTotalPages() : 1;
		while (currentPage<totalPages) {
			Suppliers subset = getSuppliers(filter, currentPage+1);
			if (subset!=null && subset.getSupplierSubset()!=null) {
				if (r.getSupplierSubset()==null) r.setSupplierSubset(new java.util.ArrayList<SupplierSubset>());
				r.getSupplierSubset().addAll(subset.getSupplierSubset());
				currentPage = subset.getCurrentPage();
			} else {
				currentPage++;
			}
		}
		return r;
	}

	/**
	 * A page of suppliers matching a filter.
	 *
	 * @param filter		The filter (key=value), or null for all.
	 * @param page			The page.
	 * @return				The page.
	 * @throws Exception	If something fails.
	 */
	public Suppliers getSuppliers(String filter, int page) throws Exception {
		boolean hasFilter = filter!=null && filter.trim().length()>0;
		String query = (hasFilter ? "?" + filter.trim() : "") + (page>1 ? (hasFilter ? "&" : "?") + "page=" + page : "");
		StringBuffer result = callFortnox("/suppliers/", query.isEmpty() ? null : query, null);
		ErrorInformation e = checkIfError(result);
		if (e==null) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			return JAXB.unmarshal(in, Suppliers.class);
		}
		throw new FortnoxException(e);
	}

	/**
	 * Creates or updates a supplier
	 * 
	 * @param supplier		The supplier to persist.
	 * @param createNew		True if the supplier should be created.
	 * @return  			The supplier.
	 * @throws Exception	If something goes wrong.
	 */
	public Supplier setSupplier(Supplier supplier, boolean createNew) throws Exception {
		
		StringWriter result = new StringWriter();
		JAXB.marshal(supplier, result);
        
        StringBuffer output = callFortnox("/suppliers" + 
        		(!createNew ? "/" + supplier.getSupplierNumber() : "")
        		, null,
        		result.getBuffer(),
        		null, // Headers
        		(!createNew ? "put" : null));
        
        ErrorInformation e = checkIfError(output);

        Supplier c = new Supplier();
        
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_CUSTOMER.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}
        
	}
	
	/**
	 * Reads a vendor / supplier from database using supplierNo.
	 * If supplier doesn't exist, null is returned.
	 * 
	 * @param supplierNo		The supplier number (Fortnox's supplier number)
	 * @return	Supplier if exists. Otherwise null.
	 * @throws Exception	If something goes wrong
	 */
	public Supplier getSupplierBySupplierNo(String supplierNo) throws Exception {
		
		if (supplierNo==null) 
			return null;
		
		Supplier c = new Supplier();
		// Create request
		String getStr = URLEncoder.encode(supplierNo, "UTF-8");
		StringBuffer result = callFortnox("/suppliers/", getStr, null);
		
		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_CUSTOMER.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}
		
	}
	
	/**
	 * Read a supplier from database using tax id. All suppliers are read at the first call.
	 * This method is synchronized to prevent other processes from running this method simultaneously. 
	 * 
	 * To reset the supplier-to-tax-id map (re-read from fortnox, call resetSupplierMaps
	 * 
	 * @param	taxId			The tax id we're searching for
	 * @param	isCompany		If we're looking for a company (not private person).
	 * @see		resetSupplierMap
	 * @return 	Supplier, null if not found.
	 * @throws 	Exception	if something goes wrong.
	 */
	public synchronized Supplier getSupplierByTaxId(String taxId, boolean isCompany) throws Exception {
		taxId = formatTaxId(taxId, isCompany);
		if (m_supplierTaxIdLookupMap==null) {
			m_supplierTaxIdLookupMap = new TreeMap<String, SupplierSubset>();
			
			Suppliers suppliers = getSuppliers();
			if (suppliers!=null && suppliers.getSupplierSubset()!=null) {
				for(SupplierSubset c: suppliers.getSupplierSubset()) {
					if (c.getOrganisationNumber()!=null && c.getOrganisationNumber().trim().length()>0) {
						m_supplierTaxIdLookupMap.put(c.getOrganisationNumber(), c);
						logger.debug("Adding '" + c.getOrganisationNumber() + "' " + c.getName() + " supplierNo " + c.getSupplierNumber());
					}
				}
			}
			while(suppliers.getTotalPages()>suppliers.getCurrentPage()) {
				// Pause not to exceed call limit
				Thread.sleep(100);
				suppliers = getSuppliers(suppliers.getCurrentPage()+1);
				
				if (suppliers!=null && suppliers.getSupplierSubset()!=null) {
					for(SupplierSubset c: suppliers.getSupplierSubset()) {

						if (c.getOrganisationNumber()!=null && c.getOrganisationNumber().trim().length()>0) {
							m_supplierTaxIdLookupMap.put(c.getOrganisationNumber(), c);
							logger.debug("Adding '" + c.getOrganisationNumber() + "' " + c.getName() + " supplierno " + c.getSupplierNumber());
						}
						
					}
				}
				
			}
			
		}
		SupplierSubset contact = m_supplierTaxIdLookupMap.get(taxId);
		if (contact==null && taxId.length()==13) {
			contact = m_supplierTaxIdLookupMap.get(taxId.substring(2));
		}
		if (contact==null) {
			logger.warn("Could not find '" + taxId + "'");
			return null;
		} else {
			return getSupplierBySupplierNo(contact.getSupplierNumber());
		}
	}
	
	
	/**
	 * Creates or updates a payment (customer)
	 * 
	 * @param payment		The payment to be updated.
	 * @return				The invoice payment.
	 * @throws Exception	If something goes wrong.
	 */
	public InvoicePayment setCustomerPayment(InvoicePayment payment) throws Exception {

		StringWriter result = new StringWriter();
		JAXB.marshal(payment, result);
		
        StringBuffer output = callFortnox("/invoicepayments" + 
        		(payment.getNumber()!=null && payment.getNumber()>0 ? "/" + payment.getNumber() : ""), 
        		null, 
        		result.getBuffer(),
        		null, // Headers
        		(payment.getNumber()!=null && payment.getNumber()>0 ? "put" : null) // method
        		);
		
        InvoicePayment out = null;
        
        ErrorInformation e = checkIfError(output);
        
        if (e!=null) {
        	logger.error(result.toString() + " : " + e.getMessage());
        	throw new FortnoxException(e);
        } else {
	        StringReader reader = new StringReader(output.toString());
	        if (output!=null && output.length()>0) {
	        	// Try to create invoice payment
	        	try {
	        		out = JAXB.unmarshal(reader, InvoicePayment.class);
	        	} catch (Exception ee) {
	        		// If the output can't be parsed some unexpected result occurred
	        		logger.error("Unparsable XML: " + output.toString());
	        		throw (ee);
	        	}
	        }
	        return out;
        }
		
	}
	
	/**
	 * Removes non-writable fields. Use to purge data before writing 
	 * an invoice to Fortnox.
	 * 
	 * @param invoice
	 */
	private void removeNonWritableFields(Invoice invoice) {
		if (invoice.getBasisTaxReduction()!=null) {
			invoice.setBasisTaxReduction(null);
		}
		if (invoice.getTotalToPay()!=null) {
			invoice.setTotalToPay(null);
		}
		if (invoice.getWarehouseReady()!=null) {
			invoice.setWarehouseReady(null);
		}
		if (invoice.getVoucherNumber()!=null) {
			invoice.setVoucherNumber(null);
		}
		if (invoice.getVoucherSeries()!=null) {
			invoice.setVoucherSeries(null);
		}
		if (invoice.getVoucherYear()!=null) {
			invoice.setVoucherYear(null);
		}
		if (invoice.getRoundOff()!=null) {
			invoice.setRoundOff(null);
		}
	}
	
	/**
	 * Creates or updates an invoice.
	 * 
	 * @param invoice			The invoice to be updated.
	 * @throws Exception		If something goes wrong.
	 * @throws FortnoxScopeException		If this is not allowed. 
	 * @return	The invoice.
	 */
	public Invoice setInvoice(Invoice invoice) throws FortnoxScopeException, FortnoxInvoiceException, Exception {
		return writeInvoice(invoice, false);
	}

	/**
	 * Creates an invoice, with the document number it has if set (else the next in the series).
	 * Unlike {@link #setInvoice(Invoice)}, a document number doesn't make it an update.
	 *
	 * @param invoice			The invoice to create.
	 * @return					The invoice created.
	 * @throws Exception		If something goes wrong, ie the number is taken.
	 */
	public Invoice createInvoice(Invoice invoice) throws FortnoxScopeException, FortnoxInvoiceException, Exception {
		return writeInvoice(invoice, true);
	}

	private Invoice writeInvoice(Invoice invoice, boolean create) throws FortnoxScopeException, FortnoxInvoiceException, Exception {

		StringWriter result = new StringWriter();
		String invoiceDocumentNo = null;
        
        // Remove totals from invoice lines (read only)
        for (InvoiceRow ir : invoice.getInvoiceRows().getInvoiceRow()) {
        	ir.setTotal(null);
        	// Replace non-allowed characters and truncate if description is too long
        	if (ir.getDescription()!=null) {
        		ir.setDescription(ir.getDescription().replace('|', ';'));
        		ir.setDescription(ir.getDescription().substring(0, Math.min(ir.getDescription().length(), 50)));
        		ir.setDescription(FortnoxUtil.removeNonAllowedCharacters(ir.getDescription()));
        	}
        	if (!useArticles) {
        		ir.setArticleNumber(null);
        	}
        }
        
        // Check for fields that are too long etc.
        validateInvoice(invoice);
        
        // Remove any fields that are non-writable but still is here
        removeNonWritableFields(invoice);
        
		JAXB.marshal(invoice, result);
       
		invoiceDocumentNo = invoice.getDocumentNumber()!=null ? invoice.getDocumentNumber().trim() : null;
		boolean update = !create && invoiceDocumentNo!=null && invoiceDocumentNo.length()>0;

        StringBuffer output = callFortnox("/invoices" +
        		(update ? "/" + invoiceDocumentNo : ""),
        		null,
        		result.getBuffer(),
        		null, // Headers
        		(update ? "put" : null) // method
        		);
		
        Invoice out = null;
        
        ErrorInformation e = checkIfError(output);
        
        if (e!=null) {
        	logger.error(result.toString() + " : " + e.getMessage());
        	if (FortnoxConstants.ERROR_NO_CUSTOMER_INVOICE_SCOPE.equals(e.getCode())) {
        		throw new FortnoxScopeException(e);
        	} else {
        		throw new FortnoxInvoiceException(e, invoiceDocumentNo);
        	}
        } else {
	        StringReader reader = new StringReader(output.toString());
	        if (output!=null && output.length()>0) {
	        	// Try to create invoice
	        	out = JAXB.unmarshal(reader, Invoice.class);
	        }
	        return out;
        }
        
	}

	/**
	 * Creates or updates a voucher.
	 * 
	 * @param voucher			The voucher to be updated / created.
	 * @throws Exception		If something goes wrong.
	 * @throws FortnoxException	Fortnox error if occured.
	 * @throws FortnoxScopeException		If this is not allowed. 
	 * @return 					The voucher created / updated.
	 */
	public Voucher setVoucher(Voucher voucher) throws FortnoxScopeException, FortnoxException, Exception {
		return setVoucher(voucher, null);
	}

	/**
	 * Creates or updates a voucher in the given financial year.
	 * 
	 * @param voucher			The voucher to be updated / created.
	 * @param financialYearId	The id of the financial year (see getFinancialYear), or null for the
	 * 							year Fortnox chooses.
	 * @throws Exception		If something goes wrong.
	 * @throws FortnoxException	Fortnox error if occured.
	 * @throws FortnoxScopeException		If this is not allowed. 
	 * @return 					The voucher created / updated.
	 */
	public Voucher setVoucher(Voucher voucher, Integer financialYearId) throws FortnoxScopeException, FortnoxException, Exception {
		
		StringWriter result = new StringWriter();

        JAXB.marshal(voucher, result);
       
        StringBuffer output = callFortnox("/vouchers" + 
        		(voucher.getVoucherNumber()!=null && voucher.getVoucherNumber()>0 ? "/" + voucher.getVoucherNumber() : ""), 
        		financialYearId!=null ? "?financialyear=" + financialYearId : null, 
        		result.getBuffer(),
        		null, // Headers
        		(voucher.getVoucherNumber()!=null && voucher.getVoucherNumber()>0 ? "put" : null) // method
        		);
		
        ErrorInformation e = checkIfError(output);
        
        Voucher out = null;
        if (e!=null) {
        	logger.error(result.toString() + " : " + e.getMessage());
        	if (FortnoxConstants.ERROR_NO_VOUCHER_SCOPE.equals(e.getCode())) {
        		throw new FortnoxScopeException(e);
        	} else {
        		throw new FortnoxException(e);
        	}
        } else {
	        StringReader reader = new StringReader(output.toString());
	        if (output!=null && output.length()>0) {
	        	// Try to create invoice
	        	out = JAXB.unmarshal(reader, Voucher.class);
	        }
	        return out;
        }
        
	}

	/**
	 * Creates a file voucher connection.
	 * 
	 * @param fileId			The id of the uploaded file.
	 * @param voucherNo			The voucher number to attach to.
	 * @param voucherSeries		The voucher series of the number to attach to.
	 * @param financialYearDate	The financial year of the voucher number. If null, current year is used.
	 * @return		If successful, a voucher file connection.
	 * @throws Exception 		If something goes wrong
	 */
	public VoucherFileConnection setVoucherFileConnection(String fileId, String voucherNo, String voucherSeries, Date financialYearDate) throws Exception {
		
		VoucherFileConnection req = new VoucherFileConnection();
		
		req.setFileId(fileId);
		req.setVoucherNumber(voucherNo);
		req.setVoucherSeries(voucherSeries);
		
		StringWriter reqstr = new StringWriter();

		if (financialYearDate==null) {
			financialYearDate = Calendar.getInstance().getTime();
		}
		
		JAXB.marshal(req, reqstr);
		
        StringBuffer output = callFortnox("/voucherfileconnections?financialyeardate=" + FortnoxClient3.s_dfmt.format(financialYearDate), 
        		null, 
        		reqstr.getBuffer(),
        		null, // Headers
        		"post" // method
        		);
		
        ErrorInformation e = checkIfError(output);
        
        VoucherFileConnection out = null;
        if (e!=null) {
        	logger.error(req.toString() + " : " + e.getMessage());
        	throw new FortnoxException(e);
        } else {
	        StringReader reader = new StringReader(output.toString());
	        if (output!=null && output.length()>0) {
	        	// Try to create invoice
	        	out = JAXB.unmarshal(reader, VoucherFileConnection.class);
	        }
	        return out;
        }

		
	}
	
	public Currency getCurrency(String currency) throws Exception {
		
		if (currency==null) 
			return null;
		
		Currency c = new Currency();
		// Create request
		String getStr = URLEncoder.encode(currency, "UTF-8");
		StringBuffer result = callFortnox("/currencies/", getStr, null);
		
		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_CURRENCY.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}
		
		
	}
	
	/**
	 * Runs validation checks on customer
	 * 
	 * @param customer
	 */
	private Customer validateCustomer(Customer customer) {
		
		// For some reason the value of the name can be too long (error code 2000107)
		if (customer==null) return customer;
		
		if (customer.getYourReference()!=null && customer.getYourReference().length()>50) {
			customer.setYourReference(customer.getYourReference().substring(0, 50));
		}
		
		if (customer.getOurReference()!=null && customer.getOurReference().length()>50) {
			customer.setOurReference(customer.getOurReference().substring(0, 50));
		}
		
		if (customer.getZipCode()!=null && customer.getZipCode().length()>10) {
			if (customer.getCity()==null || customer.getCity().trim().length()==0) {
				String[] parts = customer.getZipCode().split(" ");
				if (parts!=null) {
					if (parts.length>1) {
						customer.setCity(parts[1]);
						customer.setZipCode(parts[0]);
					} 
				}
			}
			if (customer.getZipCode().length()>10) {
				customer.setZipCode(customer.getZipCode().substring(0,10));
			}
		}
		
		return customer;
		
	}
	
	/**
	 * Runs validation checks on Invoice
	 * 
	 * @param invoice
	 */
	private Invoice validateInvoice(Invoice invoice) {
		
		if (invoice==null) return invoice;
		
		if (invoice.getYourReference()!=null && invoice.getYourReference().length()>50) {
			invoice.setYourReference(invoice.getYourReference().substring(0, 50));
		}
		
		if (invoice.getOurReference()!=null && invoice.getOurReference().length()>50) {
			invoice.setOurReference(invoice.getOurReference().substring(0, 50));
		}
		
		return invoice;
		
	}
	
	
	
	/**
	 * Creates or updates a customer
	 * 
	 * @param customer				The customer to be created / updated.
	 * @throws Exception			If something goes wrong.
	 * @return 			The customer created / updated.
	 */
	public Customer setCustomer(Customer customer) throws Exception {

		validateCustomer(customer);
		
		StringWriter result = new StringWriter();
        JAXB.marshal(customer, result);
        
        StringBuffer output = callFortnox("/customers", null, result.getBuffer());
        
        ErrorInformation e = checkIfError(output);

        Customer c = new Customer();
        
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        
	        // If there's an existing customer map based on org number, add/put this customer to that map
	        if (m_customerTaxIdLookupMap!=null && c.getOrganisationNumber()!=null && c.getOrganisationNumber().trim().length()>0) {
	        	CustomerSubset cs = m_customerTaxIdLookupMap.get(c.getOrganisationNumber());
	        	if (cs==null) {
	        		cs = new CustomerSubset(c);
	        		m_customerTaxIdLookupMap.put(c.getOrganisationNumber(), cs);
	        	}
	        }
	        
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_CUSTOMER.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}
        
	}
	
	/**
	 * Updates an existing customer (PUT). Only the fields that are set are changed.
	 *
	 * @param customer		The customer, with its customer number.
	 * @return				The customer as updated, or null if it doesn't exist.
	 * @throws Exception	If something goes wrong.
	 */
	public Customer updateCustomer(Customer customer) throws Exception {
		if (customer==null || customer.getCustomerNumber()==null || customer.getCustomerNumber().trim().isEmpty()) {
			throw new IllegalArgumentException("The customer has no customer number");
		}
		validateCustomer(customer);
		StringWriter result = new StringWriter();
		JAXB.marshal(customer, result);
		StringBuffer output = callFortnox("/customers/" + customer.getCustomerNumber().trim(), null, result.getBuffer(), null, "put");
		ErrorInformation e = checkIfError(output);
		if (e==null) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
			return JAXB.unmarshal(in, Customer.class);
		}
		if (FortnoxConstants.ERROR_CANT_FIND_CUSTOMER.equals(e.getCode())) return null;
		throw new FortnoxException(e);
	}

	/**
	 * The filter for customers, suppliers and other registers changed since a time (Fortnox's
	 * {@code lastmodified}), for {@link #getCustomers(String)} and {@link #getSuppliers(String)}.
	 *
	 * @param since		The time, in Swedish time as Fortnox keeps it.
	 * @return			The filter, ie {@code lastmodified=2026-11-17%2012:00}.
	 */
	public static String lastModifiedFilter(java.time.LocalDateTime since) {
		return "lastmodified=" + since.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'%20'HH:mm"));
	}

	/**
	 * Reads a customer / vendor from database using custNo
	 * If customer doesn't exist, null is returned.
	 * 
	 * @param custNo			The customer's customer number (in Fortnox)
	 * @return					The customer.
	 * @throws Exception		If something goes wrong.
	 */
	public Customer getCustomerByCustNo(String custNo) throws Exception {
		
		if (custNo==null) 
			return null;
		
		Customer c = new Customer();
		// Create request
		String getStr = URLEncoder.encode(custNo, "UTF-8");
		StringBuffer result = callFortnox("/customers/", getStr, null);
		
		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			if (FortnoxConstants.ERROR_CANT_FIND_CUSTOMER.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}
		
	}
	
	/**
	 * Read a customer from database using tax id. All customers are read at the first time.
	 * This method is synchronized to prevent other processes from running this method simultaneously. 
	 * 
	 * To reset the customer-to-tax-id map (re-read from fortnox, call resetContactMaps
	 * 
	 * @param	taxId			The tax id we're searching for
	 * @param	isCompany		If we're looking for a company (not private person).
	 * @see		resetCustomerMap
	 * @return 	The customer. Null if not found.
	 * @throws	Exception		If something goes wrong.
	 */
	public synchronized Customer getCustomerByTaxId(String taxId, boolean isCompany) throws Exception {
		taxId = formatTaxId(taxId, isCompany);
		if (m_customerTaxIdLookupMap==null) {
			m_customerTaxIdLookupMap = new TreeMap<String, CustomerSubset>();
			
			Customers contacts = getCustomers();
			if (contacts!=null && contacts.getCustomerSubset()!=null) {
				for(CustomerSubset c: contacts.getCustomerSubset()) {
					if (c.getOrganisationNumber()!=null && c.getOrganisationNumber().trim().length()>0) {
						m_customerTaxIdLookupMap.put(c.getOrganisationNumber(), c);
						logger.debug("Adding '" + c.getOrganisationNumber() + "' " + c.getName() + " custno " + c.getCustomerNumber());
					}
				}
			}
			while(contacts.getTotalPages()>contacts.getCurrentPage()) {
				// Pause not to exceed call limit
				Thread.sleep(100);
				contacts = getCustomers(contacts.getCurrentPage()+1);
				
				if (contacts!=null && contacts.getCustomerSubset()!=null) {
					for(CustomerSubset c: contacts.getCustomerSubset()) {

						if (c.getOrganisationNumber()!=null && c.getOrganisationNumber().trim().length()>0) {
							m_customerTaxIdLookupMap.put(c.getOrganisationNumber(), c);
							logger.debug("Adding '" + c.getOrganisationNumber() + "' " + c.getName() + " custno " + c.getCustomerNumber());
						}
						
					}
				}
				
			}
			
		}
		CustomerSubset contact = m_customerTaxIdLookupMap.get(taxId);
		if (contact==null && taxId.length()==13) {
			contact = m_customerTaxIdLookupMap.get(taxId.substring(2));
		}
		if (contact==null) {
			logger.warn("Could not find '" + taxId + "'");
			throw new Exception("Could not find '" + taxId + "'");
		} else {
			return getCustomerByCustNo(contact.getCustomerNumber());
		}
	}
	
	/**
	 * Read all articles.
	 *
	 * @return				All articles.
	 * @throws Exception	If something goes wrong.
	 */
	public Articles getArticles() throws Exception {

		Articles r = getArticles(0);

		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			Articles subset = getArticles(currentPage+1);
			r.getArticleSubset().addAll(subset.getArticleSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}

	/**
	 * A page of articles.
	 *
	 * @param page			The page.
	 * @return				A page of articles.
	 * @throws Exception	If something goes wrong.
	 */
	public Articles getArticles(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/articles/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		Articles r = new Articles();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
			return(r);

		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * All articles matching a filter, ie {@code lastmodified=2026-11-18 10:00}, all pages.
	 *
	 * @param filter		The filter, or null for all.
	 * @return				The articles.
	 * @throws Exception	If something goes wrong.
	 */
	public Articles getArticles(String filter) throws Exception {
		Articles r = getArticles(filter, 0);
		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			Articles subset = getArticles(filter, currentPage+1);
			if (subset!=null && subset.getArticleSubset()!=null) {
				r.getArticleSubset().addAll(subset.getArticleSubset());
				currentPage = subset.getCurrentPage();
			} else {
				currentPage++;
			}
		}
		return r;
	}

	/**
	 * A page of articles matching a filter.
	 *
	 * @param filter		The filter (ie {@code lastmodified=...}), or null.
	 * @param page			The page.
	 * @return				A page of articles.
	 * @throws Exception	If something goes wrong.
	 */
	public Articles getArticles(String filter, int page) throws Exception {
		if (filter==null || filter.trim().isEmpty()) return getArticles(page);
		String filterWord = filter.contains("=") ? "" : "filter=";
		StringBuffer result = callFortnox("/articles/?" + filterWord + filter.trim(), (page>1 ? "&page=" + page : null), null);
		ErrorInformation e = checkIfError(result);
		Articles r = new Articles();
		if (e==null) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			return JAXB.unmarshal(in, r.getClass());
		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Creates or updates an article. What Fortnox keeps itself (stock quantities and value) is
	 * not sent.
	 *
	 * @param article		The article.
	 * @param createNew		True to create it, false to update the article with its number.
	 * @return				The article as Fortnox keeps it.
	 * @throws Exception	If something goes wrong.
	 */
	public Article setArticle(Article article, boolean createNew) throws Exception {
		article.setQuantityInStock(null);
		article.setReservedQuantity(null);
		article.setDisposableQuantity(null);
		article.setStockValue(null);
		StringWriter body = new StringWriter();
		JAXB.marshal(article, body);
		StringBuffer output = callFortnox("/articles" +
				(!createNew ? "/" + URLEncoder.encode(article.getArticleNumber(), "UTF-8") : ""),
				null, body.getBuffer(), null, (!createNew ? "put" : null));
		ErrorInformation e = checkIfError(output);
		if (e==null) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
			return JAXB.unmarshal(in, Article.class);
		}
		throw new FortnoxException(e);
	}

	/**
	 * Reads an article from database using articleNo.
	 * If article doesn't exist, null is returned.
	 *
	 * @param articleNo			The article's article number (in Fortnox).
	 * @return					The article.
	 * @throws Exception		If something goes wrong.
	 * @throws ArticleNotFoundException	if the article is not found
	 */
	public Article getArticleByArticleNo(String articleNo) throws ArticleNotFoundException, Exception {

		if (articleNo==null)
			return null;

		Article c = new Article();
		// Create request
		String getStr = URLEncoder.encode(articleNo, "UTF-8");
		StringBuffer result = callFortnox("/articles/", getStr, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_ARTICLE_NOT_FOUND.equals(e.getCode())) {
				throw new ArticleNotFoundException(articleNo);
			} else {
				throw new FortnoxException(e);
			}
		}

	}

	/**
	 * Read all price lists.
	 *
	 * @return				All price lists.
	 * @throws Exception	If something goes wrong.
	 */
	public PriceLists getPriceLists() throws Exception {

		PriceLists r = getPriceLists(0);

		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			PriceLists subset = getPriceLists(currentPage+1);
			r.getPriceListSubset().addAll(subset.getPriceListSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}

	/**
	 * A page of price lists.
	 *
	 * @param page			The page.
	 * @return				A page of price lists.
	 * @throws Exception	If something goes wrong.
	 */
	public PriceLists getPriceLists(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/pricelists/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		PriceLists r = new PriceLists();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
			return(r);

		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Reads a price list from database using priceListCode.
	 * If price list doesn't exist, null is returned.
	 *
	 * @param code				The price list's code (in Fortnox).
	 * @return					The price list.
	 * @throws Exception		If something goes wrong.
	 */
	public PriceList getPriceListByCode(String code) throws Exception {

		if (code==null)
			return null;

		PriceList c = new PriceList();
		// Create request
		String getStr = URLEncoder.encode(code, "UTF-8");
		StringBuffer result = callFortnox("/pricelists/", getStr, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_PRICE_LIST_NOT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}

	}

	/**
	 * Read all prices in a price list.
	 *
	 * @param priceListCode	The price list code.
	 * @return				All prices in price list.
	 * @throws Exception	If something goes wrong.
	 */
	public Prices getPrices(String priceListCode) throws Exception {

		Prices r = getPrices(priceListCode, 0);

		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			Prices subset = getPrices(priceListCode, currentPage+1);
			r.getPriceSubset().addAll(subset.getPriceSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}

	/**
	 * A page of prices in a price list.
	 *
	 * @param priceListCode	The price list code.
	 * @param page			The page.
	 * @return				A page of prices.
	 * @throws Exception	If something goes wrong.
	 */
	public Prices getPrices(String priceListCode, int page) throws Exception {
		// Create request
		String getStr = URLEncoder.encode(priceListCode,"UTF-8") + "/" + (page>1 ? ("&page=" + page) : "");
		StringBuffer result = callFortnox("/prices/sublist/", getStr, null);
		ErrorInformation e = checkIfError(result);
		Prices r = new Prices();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
			return(r);

		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Reads a price from database using priceListCode, articleNumber and optionally fromQuantity.
	 * If price doesn't exist, null is returned.
	 *
	 * @param priceListCode		The price list's code (in Fortnox).
	 * @param articleNumber		The article's article number (in Fortnox).
	 * @param fromQuantity		Optional quantity from where the price is applicable.
	 * @return					The price.
	 * @throws Exception		If something goes wrong.
	 */
	public Price getPrice(String priceListCode, String articleNumber, BigDecimal fromQuantity) throws Exception {

		if (priceListCode==null || articleNumber==null)
			return null;

		Price c = new Price();
		// Create request
		String getStr = URLEncoder.encode(priceListCode, "UTF-8") + "/" + URLEncoder.encode(articleNumber, "UTF-8") + "/" + (fromQuantity != null ? fromQuantity.toString() : "");
		StringBuffer result = callFortnox("/prices/", getStr, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_PRICE_NOT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}

	}

	/**
	 * Creates or updates a price of an article in a price list.
	 *
	 * @param price			The price, with its price list, article number and from quantity.
	 * @param createNew		True to create it, false to update the existing price.
	 * @return				The price as Fortnox keeps it.
	 * @throws Exception	If something goes wrong.
	 */
	public Price setPrice(Price price, boolean createNew) throws Exception {
		StringWriter body = new StringWriter();
		JAXB.marshal(price, body);
		String path = "/prices" + (!createNew
				? "/" + URLEncoder.encode(price.getPriceList(), "UTF-8") + "/" + URLEncoder.encode(price.getArticleNumber(), "UTF-8")
					+ "/" + (price.getFromQuantity() != null ? BigDecimal.valueOf(price.getFromQuantity()).stripTrailingZeros().toPlainString() : "0")
				: "");
		StringBuffer output = callFortnox(path, null, body.getBuffer(), null, (!createNew ? "put" : null));
		ErrorInformation e = checkIfError(output);
		if (e==null) {
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
			return JAXB.unmarshal(in, Price.class);
		}
		throw new FortnoxException(e);
	}

	/**
	 * Read all projects.
	 *
	 * @return				All projects.
	 * @throws Exception	If something goes wrong.
	 */
	public Projects getProjects() throws Exception {

		Projects r = getProjects(0);

		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			Projects subset = getProjects(currentPage+1);
			r.getProjectSubset().addAll(subset.getProjectSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}

	/**
	 * A page of projects.
	 *
	 * @param page			The page.
	 * @return				A page of projects.
	 * @throws Exception	If something goes wrong.
	 */
	public Projects getProjects(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/projects/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		Projects r = new Projects();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
			return(r);

		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Reads a project from database using projectNo.
	 * If project doesn't exist, null is returned.
	 *
	 * @param projectNo			The project's project number (in Fortnox).
	 * @return					The project.
	 * @throws Exception		If something goes wrong.
	 */
	public Project getProjectByProjectNo(String projectNo) throws Exception {

		if (projectNo==null)
			return null;

		Project c = new Project();
		// Create request
		String getStr = URLEncoder.encode(projectNo, "UTF-8");
		StringBuffer result = callFortnox("/projects/", getStr, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_PROJECT_NOT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}

	}

	/**
	 * Creates or updates a project.
	 *
	 * @param project			The project to be created / updated.
	 * @param createNew			True to create new. False to update existing.
	 * @return 					The project created / updated.
	 * @throws Exception		If something goes wrong.
	 */
	public Project setProject(Project project, boolean createNew) throws Exception {

		StringWriter result = new StringWriter();
		JAXB.marshal(project, result);

		StringBuffer output = callFortnox("/projects" +
				(!createNew ? "/" + project.getProjectNumber().trim() : ""),
				null,
				result.getBuffer(),
				null, // Headers
				(!createNew ? "put" : null) // method
		);

		ErrorInformation e = checkIfError(output);

		Project c = new Project();

		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_PROJECT_NOT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}

	}

	/**
	 * 
	 * @return	The orgno of the current tenant (the Fortnox client we're working with).
	 */
	public String getTenantOrgNo() {
		if (!hasCredentials()) 
			return null;
		return (credentialsProvider.getOrgNo());
	}
	
	/**
	 * Read all terms of deliveries.
	 *
	 * @return				All terms of deliveries.
	 * @throws Exception	If something goes wrong.
	 */
	public TermsOfDeliveries getTermsOfDeliveries() throws Exception {
		// Create request
		StringBuffer result = callFortnox("/termsofdeliveries", null, null);
		ErrorInformation e = checkIfError(result);
		TermsOfDeliveries r = new TermsOfDeliveries();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
			return(r);

		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Reads a term of delivery from database using code.
	 * If term of delivery doesn't exist, null is returned.
	 *
	 * @param code			The term of delivery's code (in Fortnox).
	 * @return				The term of delivery.
	 * @throws Exception	If something goes wrong.
	 */
	public TermsOfDelivery getTermsOfDeliveryByCode(String code) throws Exception {

		if (code==null)
			return null;

		TermsOfDelivery c = new TermsOfDelivery();
		// Create request
		String getStr = URLEncoder.encode(code, "UTF-8");
		StringBuffer result = callFortnox("/termsofdeliveries/", getStr, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_TERMS_OF_DELIVERY_NOT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}

	}

	/**
	 * Read all terms of payments.
	 *
	 * @return				All terms of payments.
	 * @throws Exception	If something goes wrong.
	 */
	public TermsOfPayments getTermsOfPayments() throws Exception {

		TermsOfPayments r = getTermsOfPayments(0);

		int currentPage = 1;
		int totalPages = r.getTotalPages();
		while (currentPage<totalPages) {
			TermsOfPayments subset = getTermsOfPayments(currentPage+1);
			r.getTermsOfPaymentSubset().addAll(subset.getTermsOfPaymentSubset());
			currentPage = subset.getCurrentPage();
		}

		return r;
	}

	/**
	 * A page of terms of payments.
	 *
	 * @param page			The page.
	 * @return				A page of terms of payments.
	 * @throws Exception	If something goes wrong.
	 */
	public TermsOfPayments getTermsOfPayments(int page) throws Exception {
		// Create request
		StringBuffer result = callFortnox("/termsofpayments/", (page>1 ? ("?page=" + page) : null), null);
		ErrorInformation e = checkIfError(result);
		TermsOfPayments r = new TermsOfPayments();
		if (e==null) {

			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			r = JAXB.unmarshal(in,  r.getClass()); //NOI18N
			return(r);

		} else {
			throw new FortnoxException(e);
		}
	}

	/**
	 * Reads a term of payment from database using code.
	 * If term of payment doesn't exist, null is returned.
	 *
	 * @param code			The term of payment's code (in Fortnox).
	 * @return				The term of payment.
	 * @throws Exception	If something goes wrong.
	 */
	public TermsOfPayment getTermsOfPaymentByCode(String code) throws Exception {

		if (code==null)
			return null;

		TermsOfPayment c = new TermsOfPayment();
		// Create request
		String getStr = URLEncoder.encode(code, "UTF-8");
		StringBuffer result = callFortnox("/termsofpayments/", getStr, null);

		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
			c = JAXB.unmarshal(in, c.getClass());
			return(c);
		} else {
			if (FortnoxConstants.ERROR_TERMS_OF_PAYMENT_FOUND.equals(e.getCode())) {
				return null;
			} else {
				throw new FortnoxException(e);
			}
		}

	}
	
	/**
	 * Sets a term of payment. Creates it if it doesn't exist.
	 * 
	 * @param mp			The term of payment
	 * @return				The created / updated term of payment.
	 * @throws Exception	If something goes wrong.
	 */
	public TermsOfPayment setTermsOfPayment(TermsOfPayment mp) throws Exception {
		
		if (mp==null) return null;

		boolean createNew = mp.getUrl()==null;
		
		StringWriter result = new StringWriter();
		JAXB.marshal(mp, result);
        
        StringBuffer output = callFortnox("/termsofpayments" + 
        		(!createNew ? "/" + mp.getCode() : "")
        		, null,
        		result.getBuffer(),
        		null, // Headers
        		(!createNew ? "put" : null));
        
        ErrorInformation e = checkIfError(output);

        TermsOfPayment c = new TermsOfPayment();
        
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(output.toString().getBytes()), "UTF-8"));
	        c = JAXB.unmarshal(in, c.getClass());
	        return(c); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	

	/**
	 * Resets the tax id / customer map
	 * @deprecated 	Use resetCustomerMap instead.
	 * @since 		1.8.7
	 */
	public void resetContactMaps() {
		resetCustomerMap();
	}
	
	/**
	 * Resets the tax id / customer map
	 */
	public void resetCustomerMap() {
		m_customerTaxIdLookupMap = null;
	}
	
	/**
	 * Resets the tax id / supplier map
	 */
	public void resetSupplierMap() {
		m_supplierTaxIdLookupMap = null;
	}
	
	public static String formatTaxId(String taxId, boolean isCompany) {
		if (taxId==null) return null;
		if (!taxId.contains("-")) {
			String lastDigits = taxId.substring(taxId.length()-4, taxId.length());
			String firstDigits = taxId.substring(0, taxId.length()-4);
			taxId = firstDigits + "-" + lastDigits;
		}
		if (taxId.length()==11 && !isCompany) {
			if (taxId.startsWith("0") || taxId.startsWith("1")) {
				taxId = "00" + taxId;
			} else {
				taxId = "19" + taxId;
			}
		}
		return taxId;
		
	}
	
	/**
	 * Checks if the buffer contains a fortnox error message.
	 * 
	 * @param buf			The sting buffer to parse.
	 * @return				An ErrorInformation struct.
	 * @throws		Exception if something goes wrong.
	 */
	public ErrorInformation checkIfError(StringBuffer buf) throws Exception {
		org.notima.api.fortnox.entities3.ErrorInformation e = null;
		// Find first new line
		int n = buf.toString().indexOf('\n');
		int m = buf.toString().indexOf("<ErrorInformation>", n);
		if (m-n>0) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(buf.toString().getBytes()), "UTF-8"));
			e = new org.notima.api.fortnox.entities3.ErrorInformation();
	        e = (org.notima.api.fortnox.entities3.ErrorInformation)JAXB.unmarshal(in, ErrorInformation.class); //NOI18N
		}
		return(e);
	}

	public String getBaseUrl() {
		return m_baseUrl;
	}

	public void setBaseUrl(String m_baseUrl) {
		this.m_baseUrl = m_baseUrl;
	}

	/**
	 * Converts a java date into an XML-date
	 * 
	 * @param date		The date to convert.
	 * @return			A date in XMLGregorianCalendar format.
	 * @throws DatatypeConfigurationException	If something goes wrong.
	 */
	public static XMLGregorianCalendar getXMLDate(java.util.Date date) throws DatatypeConfigurationException {
		GregorianCalendar cal = new GregorianCalendar();
		XMLGregorianCalendar date2 = null;
		if (date!=null) {
			cal.setTime(date);
			date2 = javax.xml.datatype.DatatypeFactory.newInstance().newXMLGregorianCalendar(cal);
		}
		return date2;
	}
	
	public CompanySetting getCompanySetting() throws Exception{
		CompanySetting cs = new CompanySetting();
		
		StringBuffer result = callFortnox("/settings/company", null, null);
		
		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        cs = JAXB.unmarshal(in, cs.getClass());
	        return(cs); 
		} else {
			if (e.getCode().equals(FortnoxConstants.ERROR_NOT_AUTH_FOR_SCOPE)) {
				throw new FortnoxScopeException(e);
			} else 
				throw new FortnoxException(e);
		}
	}
	
	public boolean markReminderAsSent(Invoice invoice) throws Exception{
		return markReminderAsSent(invoice.getDocumentNumber());
	}
	
	public boolean markReminderAsSent(String documentNo) throws Exception {
		invoiceGetAction(documentNo, FortnoxConstants.ACTION_INVOICE_PRINTREMINDER);
		return true;
	}

	/**
	 * Search document and field.
	 * 
	 * @param document		The document (invoice etc).
	 * @param field			The field to use when searching.
	 * @param value			The value to search for.
	 * @return				The search result as a stringBuffer (must be parsed).
	 * @throws		Exception if something goes wrong.
	 */
	public StringBuffer search(String document, String field, String value) throws Exception {
		
		String fieldStr = URLEncoder.encode(field.toLowerCase(), "UTF-8");
		String valueStr = URLEncoder.encode(value, "UTF-8");
		String callStr = "/" + document + "/?" + fieldStr + "=" + valueStr;
		StringBuffer result = getFortnox(callStr, null);
		
		ErrorInformation e = checkIfError(result);
		
		if (e==null) {
	        return(result); 
		} else {
			throw new FortnoxException(e);
		}
		
	}
	
	public boolean isUseArticles() {
		return useArticles;
	}

	public void setUseArticles(boolean useArticles) {
		this.useArticles = useArticles;
	}
	

	/**
	 * Retrieve SIE file
	 * 
	 * @param sieType			1 (Year balance), 2 (Period Balance), 3 (Object Balance) or 4 (Transactions). 
	 * @param financialYear		The financial year. Use getFinancialYear(Date) to find out the actual year.
	 * @return					A ByteBuffer that can be saved to a file. The bytebuffer is encoded in IBM437 / PC437
	 * @throws Exception		If something goes wrong.
	 */
	public ByteBuffer retrieveSieFile(int sieType, int financialYear) throws Exception {
		
		ByteBuffer byteBuf = callFortnoxOctetStream("/sie/" + sieType + "?financialyear=" + financialYear, null, null, null, "GET");
		
		// StringBuffer result = getFortnox("/sie/" + sieType + "?financialyear=" + financialYear, null);
			
		// Charset charset = Charset.forName("IBM437");
		// CharsetDecoder decoder = charset.newDecoder();
		// CharBuffer dest = decoder.decode(byteBuf);
		
		return (byteBuf);
		
	}
	

	/**
	 * Retrieve SIE file and saves it to a file
	 * 
	 * @param sieType			1 (Year balance), 2 (Period Balance), 3 (Object Balance) or 4 (Transactions). 
	 * @param financialYear		The financial year. Use getFinancialYear(Date) to find out the actual year.
	 * @param dir				The directory where to save the file.
	 * @param fileName			The filename part.
	 * @return					The full pathname of the file saved.
	 * @throws Exception		If something goes wring
	 */
	public String retrieveSieAndSaveToFile(int sieType, int financialYear, String dir, String fileName) throws Exception {

		ByteBuffer result = retrieveSieFile(sieType, financialYear);
		File f = new File(dir + File.separator + fileName);
		
		FileOutputStream fos = new FileOutputStream(f.getAbsoluteFile());
		fos.write(result.array());
		fos.close();
		
		return f.getAbsolutePath();
		
	}
	
	/**
	 * Upload a binary file (or at least it's uploaded as binary) to given inbox in Fortnox.
	 * 
	 * @param file			Full pathname to file to be uploaded.
	 * @param folderId		Any of 
	 * 							INBOX_SUPPLIER_INVOICES
	 * 							INBOX_VOUCHERS
	 * 							INBOX_DAILY_TAKINGS
	 * 							INBOX_ASSET_REGISTER
	 * 							INBOX_BANK_FILES
	 * @return	The FortnoxFile reference.
	 * @throws Exception 		If something goes wrong.
	 */
	public FortnoxFile uploadFile(String file, String folderId) throws Exception {
		
		FortnoxFile of = null;
		
		CloseableHttpClient httpclient = HttpClients.createDefault();
		
		File f = new File(file);
		// Build multipart upload request
		HttpEntity data = MultipartEntityBuilder.create()
				.setMode(HttpMultipartMode.BROWSER_COMPATIBLE)
				.addBinaryBody("file", f, ContentType.DEFAULT_BINARY, f.getName())
				.build();
		
		Map<String,String> headers = new TreeMap<String, String>();		
		
		headers.put("Accept", "application/xml");
		headers.putAll(getAuthorizationHeaders());
		
		// Build http request and assign multipart upload data
		HttpUriRequest request = RequestBuilder
				.post(m_baseUrl + "/3/inbox?folderid=" + folderId)
				.setEntity(data)
				.build();

		// Set headers
		if (headers!=null) {
			for (String s : headers.keySet()) {
				request.setHeader(s, headers.get(s));
			}
		}
		
		ResponseHandler<String> responseHandler = response -> {
			int status = response.getStatusLine().getStatusCode();
			HttpEntity entity = response.getEntity();
			if (status >= 200 && status < 300) {
				return entity !=null ? EntityUtils.toString(entity) : null;
			} else {
				System.err.println(EntityUtils.toString(entity));
				throw new ClientProtocolException("FolderId: " + folderId + ". Unexpected response status: " + status);
			}
		};

		registerCall();
		
		StringBuffer result = new StringBuffer(httpclient.execute(request, responseHandler));
		
		ErrorInformation e = checkIfError(result);
		
		StringReader r = new StringReader(result.toString());
		
		if (e==null) {
			of = JAXB.unmarshal(r, FortnoxFile.class);
		} else {
			throw new FortnoxException(e);
		}
		
		return of;	
		
	}
	
	/**
	 * Returns a list of invoices with invoice date in given date.
	 * 
	 * @param fromDate			The from date to use.
	 * @param untilDate			The until date to use.
	 * @return		An Invoices struct.
	 * @throws	Exception	if something goes wrong.
	 */
	public Invoices getAllCustomerInvoicesByDateRange(Date fromDate, Date untilDate) throws Exception {
		
		StringBuffer filter = new StringBuffer();
		
		if (fromDate!=null) {
			filter.append("fromdate=" + FortnoxClient3.s_dfmt.format(fromDate));
		}
		if (untilDate!=null) {
			if (filter.length()>0) {
				filter.append("&");
			}
			filter.append("todate=" + FortnoxClient3.s_dfmt.format(untilDate) );
		}
		Invoices result = getInvoices(filter.toString());
		
		return result;
		
	}
	
	/**
	 * Returns a list of invoices with invoice date in given date.
	 * 
	 * @param fromDate			The from date to use.
	 * @param untilDate			The until date to use.
	 * @return		An Invoices struct.
	 * @throws	Exception	if something goes wrong.
	 */
	public SupplierInvoices getAllSupplierInvoicesByDateRange(Date fromDate, Date untilDate) throws Exception {
		
		StringBuffer filter = new StringBuffer();
		
		if (fromDate!=null) {
			filter.append("fromdate=" + FortnoxClient3.s_dfmt.format(fromDate));
		}
		if (untilDate!=null) {
			if (filter.length()>0) {
				filter.append("&");
			}
			filter.append("todate=" + FortnoxClient3.s_dfmt.format(untilDate) );
		}
		SupplierInvoices result = getSupplierInvoices(filter.toString());
		
		return result;
		
	}
	
	
	
	/**
	 * Returns a list of unpaid customer invoices
	 * 
	 * @return	A list of unpaid customer invoices.
	 * @throws Exception	if something goes wrong
	 */
	public Invoices getUnpaidCustomerInvoices() throws Exception {
		Invoices result = getInvoices(FortnoxConstants.FILTER_UNPAID);
		return result;
	}

	/**
	 * Returns a list of unpaid and unbooked invoices (union)
	 * @return 	A list of unpaid and unbooked invoices (union)
	 * @throws Exception 	If something goes wrong.
	 */
	public Invoices getUnpaidAndUnbookedCustomerInvoices() throws Exception {
		
		Invoices unpaid = getInvoices(FortnoxConstants.FILTER_UNPAID);
		Invoices unbooked = getInvoices(FortnoxConstants.FILTER_UNBOOKED);
		Invoices result = new Invoices();
		result.setInvoiceSubset(new ArrayList<InvoiceSubset>());
		if (unpaid!=null && unpaid.getInvoiceSubset()!=null) {
			result.getInvoiceSubset().addAll(unpaid.getInvoiceSubset());
		}
		if (unbooked!=null && unbooked.getInvoiceSubset()!=null) {
			result.getInvoiceSubset().addAll(unbooked.getInvoiceSubset());
		}
		return result;
	}
	
	/**
	 * 
	 * @return	The VAT manager for this client.
	 */
	public FortnoxVATManager getVatManager() {
		return vatManager;
	}

	/**
	 * Compares the key provider.
	 * 
	 * @param that		The client to compare
	 * @return	True if the accessToken is equal.
	 */
	public boolean equals(FortnoxClient3 that) {
		if (credentialsProvider==null && that.credentialsProvider==null)
			return true;
		if (credentialsProvider==null)
			return false;
		return (credentialsProvider.equals(that.credentialsProvider));
	}
	
	/**
	 * Returns the date until which accounting is locked.
	 * If no lock exists, null is returned.
	 * 
	 * @return		Date until accounting is locked. If no lock, null.
	 * @throws Exception	If something goes wrong.
	 */
	public Date getLockedPeriodUntil() throws Exception {
		
		LockedPeriod lp = null;
		
		StringBuffer result = callFortnox("/settings/lockedperiod", null, null);
		
		ErrorInformation e = checkIfError(result);
		if (e==null) {
			// Convert returned result into UTF-8
			BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(result.toString().getBytes()), "UTF-8"));
	        lp = JAXB.unmarshal(in, LockedPeriod.class);
	        if (lp!=null) {
	        	if (lp.getEndDate()==null || lp.getEndDate().trim().length()==0)
	        		return null;
	        	return FortnoxClient3.s_dfmt.parse(lp.getEndDate());
	        } else {
	        	return null;
	        }
		} else {
			throw new FortnoxException(e);
		}
		
	}

	public WareHouseTenant getWareHouseTenant() throws Exception{
		Gson gson = new Gson();
		StringBuffer result = callFortnox("/api", "/warehouse/tenants-v3", null, null, null, null);
		WareHouseTenant tenant = gson.fromJson(result.toString(), WareHouseTenant.class);
		return tenant;
	}
	
	
	/**
	 *	Default value currently is 250 ms.
	 *  See https://developer.fortnox.se/general/regarding-fortnox-api-rate-limits/
	 *
	 * @return	The minimum time that has to pass between each call to the Fortnox API.
	 * 
	 * 
	 */
	public long getMinMillisBetweenCalls() {
		return minMillisBetweenCalls;
	}

	/**
	 * Sets the minimum time that has to pass between each call to the Fortnox APi.
	 * 	
	 * @param minMillisBetweenCalls		The minimum time in milliseconds.
	 */
	public void setMinMillisBetweenCalls(long minMillisBetweenCalls) {
		this.minMillisBetweenCalls = minMillisBetweenCalls;
	}

	/**
	 * Register that a HTTP-call to the Fortnox API has been made.
	 */
	private void registerCall() {
		
		lastCall = Calendar.getInstance().getTimeInMillis();
		if (firstCall==null)
			firstCall = lastCall.longValue();
		
		totalCalls++;
		
	}

	/**
	 * Waits if necessary to avoid hitting the rate limit.
	 */
	private void rateLimit() {
		rateLimit(null);
	}
	
	/**
	 * Waits if necessary to avoid hitting the rate limit.
	 * 
	 * @param	seconds		If non null, wait for this many seconds regardless of other variables.
	 */
	private synchronized void rateLimit(Integer seconds) {
		
		if (seconds!=null && seconds.intValue()>0) {
			try {
				Thread.sleep(seconds.intValue() * 1000);
				logger.warn("Forced rate-limit sleep for " + seconds + " seconds");
				return;
			} catch (InterruptedException e) {
				e.printStackTrace();
				return;
			}
		}
		
		if (lastCall==null) return;
		
		long now = Calendar.getInstance().getTimeInMillis();
		long diff = now - lastCall;
		if (diff < minMillisBetweenCalls) {
			try {
				Thread.sleep(minMillisBetweenCalls-diff);
				logger.debug("Rate-limit sleep for " + (minMillisBetweenCalls-diff) + " ms");
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		
	}
	
	/**
	 * Calculates the call rate per minute for this client.
	 * 
	 * @return		The estimated calls per minute.
	 */
	public double calculateCallRate() {

		if (firstCall==null) return 0;
		
		// Calculated milliseconds
		long period = lastCall - firstCall;
		long seconds = Math.round(period / 1000);
		
		if (seconds==0) return (double)totalCalls;
		
		logger.info("{} calls in {} seconds.", totalCalls, seconds);
		
		return ((double)totalCalls / (seconds/60.0) );
		
	}
	
	
}
