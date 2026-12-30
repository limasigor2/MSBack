package com.ntr.MSForm.forms;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "form_drafts")
public class FormDraft {

	@Id
	@Column(name = "form_id")
	private UUID formId;

	@Column(nullable = false, columnDefinition = "text")
	private String document;

	@Column(nullable = false)
	private long revision;

	protected FormDraft() {
	}

	public FormDraft(Form form, String document) {
		this.formId = form.getId();
		this.document = document;
		this.revision = 1;
	}

	public UUID getFormId() {
		return formId;
	}

	public String getDocument() {
		return document;
	}

	public long getRevision() {
		return revision;
	}

	public void update(String document) {
		this.document = document;
		this.revision++;
	}
}
