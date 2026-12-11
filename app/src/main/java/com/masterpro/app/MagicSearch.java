package com.masterpro.app;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Pattern;

/** Stateless search helpers; retains existing normalization and matching rules. */
final class MagicSearch {
    private static final Pattern SEARCH=Pattern.compile("[\\s\\p{Pd}]+");
    private static final Pattern NON_DIGIT=Pattern.compile("[^0-9]");
    private static final Pattern PHONE_QUERY=Pattern.compile("[+0-9()\\s-]+");
    private static final Pattern PHONE_SPLIT=Pattern.compile("[;\\n,]+");
    private static final Pattern WORD_SPLIT=Pattern.compile("\\s+");
    private MagicSearch() {}
    static String normalize(String value){return SEARCH.matcher(value.toLowerCase(Locale.ROOT)).replaceAll("");}
    static String normalizePhone(String phone){String value=NON_DIGIT.matcher(phone).replaceAll("");return value.length()==11&&value.startsWith("8")?"7"+value.substring(1):value;}
    static ArrayList<String> phoneNumbers(String value){ArrayList<String> result=new ArrayList<>();for(String part:PHONE_SPLIT.split(value)){String n=part.trim();if(!n.isEmpty())result.add(n);}return result;}
    static java.util.Set<String> exactPhones498(String value){java.util.Set<String> result=new java.util.HashSet<>();for(String part:phoneNumbers(value)){String n=normalizePhone(part);if(n.length()>=7)result.add(n);}return result;}
    static boolean intersectsPhones498(String value,java.util.Set<String> numbers){if(numbers.isEmpty())return false;for(String part:phoneNumbers(value))if(numbers.contains(normalizePhone(part)))return true;return false;}
    static String phoneQuery(String query){return PHONE_QUERY.matcher(query).matches()?normalizePhone(query):"";}
    static boolean matchesPhone(String phone,String query){return matchesPhoneDigits(phone,phoneQuery(query));}
    static boolean matchesPhoneDigits(String phone,String digits){if(digits.isEmpty())return false;for(String n:phoneNumbers(phone))if(normalizePhone(n).contains(digits))return true;return false;}
    static String[] words(String query){String[] tokens=WORD_SPLIT.split(query);for(int i=0;i<tokens.length;i++)tokens[i]=normalize(tokens[i]);return tokens;}
    static boolean matchesWords(String value,String[] tokens){String normalized=normalize(value);for(String t:tokens)if(!t.isEmpty()&&!normalized.contains(t))return false;return true;}
}
