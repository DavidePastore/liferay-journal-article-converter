package com.github.davidepastore.liferay;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.select.Elements;

import com.github.davidepastore.liferay.util.SimpleLocaleUtil;
import com.liferay.journal.model.JournalArticle;

/**
 * Test double for {@link JournalArticle}, built from the article's XML content.
 * <p>
 * {@link JournalArticle} has well over a hundred methods and Liferay adds more in
 * every release, so instead of implementing all of them this creates a dynamic
 * proxy that answers only the methods the converter uses. Any other call fails
 * with an {@link UnsupportedOperationException}.
 */
public class MockedJournalArticle {

	private String content;

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	/**
	 * @return Returns a {@link JournalArticle} backed by this mock.
	 */
	public JournalArticle asJournalArticle() {
		return (JournalArticle) Proxy.newProxyInstance(
			JournalArticle.class.getClassLoader(), new Class<?>[] {JournalArticle.class},
			(proxy, method, args) -> invoke(proxy, method, args));
	}

	private Object invoke(Object proxy, Method method, Object[] args) {
		switch (method.getName()) {
			case "getContent":
				return content;
			case "getContentByLocale":
				return getContentByLocale((String) args[0]);
			case "getDefaultLanguageId":
				return getDefaultLocale();
			case "getTitle":
				return null;
			case "toString":
				return "MockedJournalArticle";
			case "hashCode":
				return System.identityHashCode(proxy);
			case "equals":
				return proxy == args[0];
			default:
				throw new UnsupportedOperationException("MockedJournalArticle does not mock " + method);
		}
	}

	private String[] getAvailableLocales() {
		Document document = Jsoup.parse(content);
		return document.select("root").first().attr("available-locales").split(",");
	}

	private String getDefaultLocale() {
		Document document = Jsoup.parse(content);
		return document.select("root").first().attr("default-locale");
	}

	private String getContentByLocale(String languageId) {
		Document document = Jsoup.parse(content, "", Parser.xmlParser());
		Locale localeToUse = null;
		for (String availableLocale : getAvailableLocales()) {
			Locale locale = SimpleLocaleUtil.buildLocale(availableLocale);
			if(locale.getLanguage().startsWith(languageId)){
				localeToUse = locale;
			}
		}

		if(localeToUse == null){
			localeToUse = SimpleLocaleUtil.buildLocale(getDefaultLocale());
		}

		String localeToString = localeToUse.toString();

		Elements dynamicContents = document.select("dynamic-content");
		for (Element element : dynamicContents) {
			if(!localeToString.equals(element.attr("language-id"))){
				element.remove();
			}
		}

		//Remove elements without children
		Elements dynamicElements = document.select("dynamic-element");
		for (Element element : dynamicElements) {
			if(element.children().isEmpty()){
				element.remove();
			}
		}

		return document.toString();
	}

}
