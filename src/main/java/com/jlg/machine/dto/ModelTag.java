package com.jlg.machine.dto;

/*
 * 
    {
        "vocabulary": "1001001",
        "vocabularyTerm": "JLG"
    }

 */
public class ModelTag {

	private String vocabulary;
	private String vocabularyTerm;
	public String getVocabulary() {
		return vocabulary;
	}
	public void setVocabulary(String vocabulary) {
		this.vocabulary = vocabulary;
	}
	public String getVocabularyTerm() {
		return vocabularyTerm;
	}
	public void setVocabularyTerm(String vocabularyTerm) {
		this.vocabularyTerm = vocabularyTerm;
	}
	public ModelTag() {
		super();
	}
	public ModelTag(String vocabulary, String vocabularyTerm) {
		super();
		this.vocabulary = vocabulary;
		this.vocabularyTerm = vocabularyTerm;
	}
	
	
}
