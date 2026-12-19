# liferay-journal-article-converter
[![Continuous Integration](https://github.com/DavidePastore/liferay-journal-article-converter/actions/workflows/workflow.yml/badge.svg?branch=7.4.x)](https://github.com/DavidePastore/liferay-journal-article-converter/actions/workflows/workflow.yml?query=branch%3A7.4.x)
[![codecov](https://codecov.io/gh/DavidePastore/liferay-journal-article-converter/branch/7.4.x/graph/badge.svg)](https://codecov.io/gh/DavidePastore/liferay-journal-article-converter/tree/7.4.x)
[![Known Vulnerabilities](https://snyk.io/test/github/davidepastore/liferay-journal-article-converter/7.4.x/badge.svg)](https://snyk.io/test/github/davidepastore/liferay-journal-article-converter/7.4.x)

This project converts a Liferay Journal Article to a Custom Java Object.


## What is behind?

This project help me in my day to day work, where I have to convert a generic JournalArticle instance content in something that I can directly use in REST. You can also use this library to do data migration.


## Install

Pick the version that matches your Liferay:

| Liferay | Version | Branch | Java |
|---|---|---|---|
| 7.4 and DXP quarterly releases | 7.4.0 | [`7.4.x`](https://github.com/DavidePastore/liferay-journal-article-converter/tree/7.4.x) | 17+ |
| 7.2 | 7.2.1 | [`7.2.x`](https://github.com/DavidePastore/liferay-journal-article-converter/tree/7.2.x) | 8+ |
| 6.2 | 6.2.0 | [`6.2.x`](https://github.com/DavidePastore/liferay-journal-article-converter/tree/6.2.x) | 7+ |

`7.4.x` is built against the latest Liferay DXP quarterly release, currently 2026.Q4, set by `liferay.dxp.version` in `pom.xml`. It still targets Java 17, so it also runs on Liferay 7.4 GA132; CI also builds and tests it against DXP 2025.Q1, which has the same APIs as GA132, on Java 17. Building it needs Java 21, and Maven downloads the Liferay APIs from [Liferay's repository](https://repository.liferay.com/nexus/content/groups/public/). Projects that use the library don't need that repository: the published pom has no Liferay BOMs or repositories, and the Liferay APIs are `provided`.

If you use Maven to manage the dependencies in your Java project (and you should!), you do not need to download; just place the following into your POM's <dependencies> section:
```xml
<dependency>
  <!-- Liferay Journal Article Converter library -->
  <groupId>com.github.davidepastore</groupId>
  <artifactId>liferay-journal-article-converter</artifactId>
  <version>7.4.0</version>
</dependency>
```


## Usage


### Basic Example

First inspect your Journal Article XML structure.

```xml
<?xml version="1.0"?>

<root available-locales="en_US,ca_ES" default-locale="en_US">
	<dynamic-element name="text" type="text" index-type="keyword" index="0">
		<dynamic-content language-id="en_US"><![CDATA[English]]></dynamic-content>
		<dynamic-content language-id="ca_ES"><![CDATA[Catalan]]></dynamic-content>
	</dynamic-element>
	<dynamic-element name="aBoolean" type="boolean" index-type="keyword" index="0">
		<dynamic-content language-id="en_US"><![CDATA[true]]></dynamic-content>
		<dynamic-content language-id="ca_ES"><![CDATA[]]></dynamic-content>
	</dynamic-element>
</root>
```

After create your Java Object that extends the ```ConvertibleJournalArticle``` object.

On Liferay 7.4 and the quarterly releases, Liferay generates the field names (e.g. `Text45852841`), so use each field's **Field Reference**, as set in the structure editor, as the `name` in `@JournalArticleField`. The converter reads the `field-reference` attribute of each `dynamic-element` and falls back to `name` when there is none.

```java
public class Foo extends ConvertibleJournalArticle {

	@JournalArticleField(title = true)
	private String title;

	@JournalArticleField(name = "text")
	private String text;

	@JournalArticleField(name = "aBoolean")
	private Boolean myMagicBoolean;
	
	
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public Boolean getMyMagicBoolean() {
		return myMagicBoolean;
	}

	public void setMyMagicBoolean(Boolean myMagicBoolean) {
		this.myMagicBoolean = myMagicBoolean;
	}
}
```

As you can see every class field has the ```JournalArticleField``` annotation. There are three different attributes for that annotation:
- ```title```: the field annotated with this will contain the title.
- ```name```: the field annotated with this will be associated with the structure field with the given name value;
- ```base```: the field annotated with this will be associated with the base nested structure field. This has sense only in a nested objects/structures.

Now simply use it:

```java
long id = 20121l;
JournalArticle journalArticle = JournalArticleLocalServiceUtil.getArticle(id);
Foo foo = new Foo();
foo.fromJournalArticle(journalArticle);
```

You could also get the Journal Article content only for a specific Locale:

```java
long id = 20121l;
JournalArticle journalArticle = JournalArticleLocalServiceUtil.getArticle(id);
Locale locale = new Locale("ca");
Foo foo = new Foo();
foo.fromJournalArticle(journalArticle, locale);
```


### List Example
This library supports lists. Let's see an example:

XML structure:

```xml
<?xml version="1.0"?>

<root available-locales="en_US,ca_ES" default-locale="en_US">
	<dynamic-element name="text" type="text" index-type="keyword" index="0">
		<dynamic-content language-id="en_US"><![CDATA[English]]></dynamic-content>
		<dynamic-content language-id="ca_ES"><![CDATA[Catalan]]></dynamic-content>
	</dynamic-element>
	<dynamic-element name="text" type="text" index-type="keyword" index="1">
		<dynamic-content language-id="en_US"><![CDATA[Second text]]></dynamic-content>
		<dynamic-content language-id="ca_ES"><![CDATA[null]]></dynamic-content>
	</dynamic-element>
	<dynamic-element name="text" type="text" index-type="keyword" index="2">
		<dynamic-content language-id="en_US"><![CDATA[Third text]]></dynamic-content>
		<dynamic-content language-id="ca_ES"><![CDATA[null]]></dynamic-content>
	</dynamic-element>
</root>
```

Java Object:

```java
public class Bar extends ConvertibleJournalArticle {

	@JournalArticleField(title = true)
	private String title;

	@JournalArticleField(name = "text")
	private List<String> text;
	
	
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}
}
```

Use it:

```java
long id = 20121l;
JournalArticle journalArticle = JournalArticleLocalServiceUtil.getArticle(id);
Bar bar = new Bar();
bar.fromJournalArticle(journalArticle);
List<String> text = bar.getText(); //This will contain a List with values of "English", "Second text" and "Third text"
```


### Nested Example
This library supports nested structures. Let's see an example:


XML structure:

```xml
<?xml version="1.0"?>

<root available-locales="en_US,ca_ES" default-locale="en_US">
	<dynamic-element name="nested" type="document_library" index-type="keyword" index="0">
		<dynamic-element name="nestedBoolean" index="0" type="boolean" index-type="keyword">
			<dynamic-content language-id="en_US"><![CDATA[true]]></dynamic-content>
		</dynamic-element>
		<dynamic-element name="nestedText" index="0" type="text" index-type="keyword">
			<dynamic-content language-id="en_US"><![CDATA[Nested Text :)]]></dynamic-content>
		</dynamic-element>
		<dynamic-content language-id="en_US"><![CDATA[{"classPK":"46245","groupId":"20127","title":"Footer.png","type":"document","uuid":"223fac3c-abe2-e24a-1097-31cd1ce030156"}]]></dynamic-content>
	</dynamic-element>
</root>
```

Java Objects:

```java
public class NestedFoo extends ConvertibleJournalArticle {

	@JournalArticleField(name = "nested")
	private NestedBar nestedBar;

	public NestedBar getNestedBar() {
		return nestedBar;
	}

	public void setNestedBar(NestedBar nestedBar) {
		this.nestedBar = nestedBar;
	}
	
	@Override
	public String toString() {
		return "nestedBar: " + nestedBar;
	}

}
```

```java
public class NestedBar extends ConvertibleJournalArticle {

	@JournalArticleField(name = "nestedBoolean")
	private Boolean myBoolean;

	@JournalArticleField(name = "nestedText")
	private String myText;

	@JournalArticleField(base = true)
	private DDMDocumentAndMedia documentsAndMedia;

	public Boolean getMyBoolean() {
		return myBoolean;
	}

	public void setMyBoolean(Boolean myBoolean) {
		this.myBoolean = myBoolean;
	}

	public String getMyText() {
		return myText;
	}

	public void setMyText(String myText) {
		this.myText = myText;
	}

	public DDMDocumentAndMedia getDocumentsAndMedia() {
		return documentsAndMedia;
	}

	public void setDocumentsAndMedia(DDMDocumentAndMedia documentsAndMedia) {
		this.documentsAndMedia = documentsAndMedia;
	}
	
	@Override
	public String toString() {
		return "[myBoolean = " + myBoolean + ", myText = " + myText + "]";
	}
}
```

Use them:

```java
long id = 20121l;
JournalArticle journalArticle = JournalArticleLocalServiceUtil.getArticle(id);
NestedFoo nestedFoo = new NestedFoo();
nestedFoo.fromJournalArticle(journalArticle);
NestedBar nestedBar = nestedFoo.getNestedBar();
System.out.println(nestedBar); //[myBoolean = true, myText = Nested Text :)]
```


## Releasing

Releases are published to Maven Central by the [Release workflow](.github/workflows/release.yml) when a `vMAJOR.MINOR.PATCH` tag is created on this branch.

1. Check that the version in `pom.xml` on `7.4.x` is the version to release plus `-SNAPSHOT`, for example `7.4.0-SNAPSHOT` for `v7.4.0`.
2. On GitHub, open **Releases → Draft a new release**, create the tag `v7.4.0` with `7.4.x` as the target, and publish the release.
3. The workflow checks that the tag is on `7.4.x` and matches the pom, sets the version to `7.4.0`, then builds, signs and publishes it, waiting until Maven Central confirms the release is live.
4. It then closes the `7.4-next` milestone as `7.4.0`, creates a new `7.4-next`, and opens a pull request that moves `7.4.x` to `7.4.1-SNAPSHOT`. GitHub doesn't start CI on pull requests opened by GitHub Actions, so close and reopen that pull request to run the required checks, then merge it.

The first two numbers of a version match the supported Liferay version (`7.4.x` is for Liferay 7.4), and the last number counts this library's releases for it.

One-time setup, in **Settings → Environments → `maven-central`** (restrict it to `v*` tags):

- `CENTRAL_TOKEN_USERNAME` and `CENTRAL_TOKEN_PASSWORD`: a user token from the [Sonatype Central Portal](https://central.sonatype.com/).
- `GPG_PRIVATE_KEY`: the ASCII-armored signing key (`gpg --armor --export-secret-keys <key id>`). Its public key must be on a public key server such as keys.openpgp.org.
- `GPG_PASSPHRASE`: the passphrase of that key.

## Issues

If you find problems, please open an issue [here](https://github.com/DavidePastore/liferay-journal-article-converter/issues).
