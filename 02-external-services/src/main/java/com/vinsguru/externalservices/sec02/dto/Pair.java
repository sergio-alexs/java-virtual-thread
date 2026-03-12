package com.vinsguru.externalservices.sec02.dto;

import java.util.Map;

public record Pair(String code, Map<String, Flight> map) {
}
