package com.example.demo.dto;

public class SummaryRequest {

    private String text;
    private String length;

    public SummaryRequest() {
    }

    public SummaryRequest(String text, String length) {
        this.text = text;
        this.length = length;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLength() {
        return length;
    }

    public void setLength(String length) {
        this.length = length;
    }
}