package dev.justtalk;

import java.util.*;
import java.util.regex.*;

/** Predictable, opt-out formatting. Verbatim bypasses every transformation. */
public final class Format {
    public static final String[] STYLES = {"Natural", "Formal", "Casual", "Lowercase", "Excited", "Verbatim"};
    public static final String[] EXPLAIN = {"Sentence case and light cleanup", "Keep final punctuation",
        "Drop the last period", "Relaxed lowercase chat", "End statements with enthusiasm", "Exact speech engine output"};
    private final Map<String,String> words, snippets;
    private final boolean fillers, commands, repairs;
    public Format(Map<String,String> words, Map<String,String> snippets,
                  boolean fillers, boolean commands, boolean repairs) {
        this.words = new LinkedHashMap<>(words);
        this.snippets = new LinkedHashMap<>(snippets);
        this.fillers = fillers;
        this.commands = commands;
        this.repairs = repairs;
    }
    private static final String CLOCK = "(?:\\d{1,2}(?::\\d{2})?|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve)\\s*(?:[ap]\\.?\\s?m\\.?)";
    private static final String DAY = "(?:mon|tues|wednes|thurs|fri|satur|sun)day";
    private static String correct(String text, String type) {
        return text.replaceAll("(?iu)\\b(?:" + type + ")[, ]+(?:no[, ]+)?(?:actually|make that|i mean)[, ]+(" + type + ")(?!\\p{L})","$1");
    }
    private static final String[][] MARKS = {
        {"new paragraph","\n\n"},{"new line","\n"},{"question mark","?"},{"exclamation (?:point|mark)","!"},
        {"full stop|period","."},{"comma",","},{"semicolon",";"},{"colon",":"},
        {"open parenthesis"," ("},{"close parenthesis",")"},{"bullet point","\n• "}
    };

    /** Consider only boundary characters. Never log or persist editor context. */
    public static String spaced(String value, int left, int right, String language) {
        if(value.isEmpty() || language.matches("(?i)^(zh|ja|th|km|lo|my)(-.*)?$"))return value;
        int first=value.codePointAt(0),last=value.codePointBefore(value.length());
        boolean before=(Character.isLetterOrDigit(left)||".!?,:;)]".indexOf(left)>=0)
                &&Character.isLetterOrDigit(first);
        boolean after=(Character.isLetterOrDigit(last)||".!?,:;)]".indexOf(last)>=0)
                &&Character.isLetterOrDigit(right);
        return (before?" ":"")+value+(after?" ":"");
    }
    public String render(String raw, String style, String language) {
        if ("Verbatim".equals(style)) return raw;
        String text = raw.trim();
        boolean en = language.equalsIgnoreCase("en") || language.toLowerCase(Locale.ROOT).startsWith("en-");
        if (en && fillers) {
            String clean = text.replaceAll("(?iu)(?<![\\p{L}\\p{N}])(?:u+h+|u+m+|e+r+m+)[, ]*(?![\\p{L}\\p{N}])","").trim();
            if (!clean.isEmpty()) text = clean;
        }
        if (en && repairs) text = correct(correct(text,CLOCK),DAY);
        if (en && commands) {
            for (String[] pair : MARKS) {
                text = text.replaceAll("(?iu) *(?<![\\p{L}\\p{N}])(?:" + pair[0] + ")(?![\\p{L}\\p{N}])",
                        Matcher.quoteReplacement(pair[1]));
            }
            text = text.replaceAll("\\n +","\n").replace("( ","(").replaceAll(" +"," ").trim();
            if (text.matches("(?is)(?:number )?(?:one|1)\\b.*\\bnumber (?:two|2)\\b.*")) {
                text = text.replaceFirst("(?i)^(?:(?:number )?(?:one|1))\\b[.,: ]*","1. ");
                String[] nums = {"one","two","three","four","five","six","seven","eight","nine","ten"};
                for (int n=2;n<=10;n++)
                    text = text.replaceAll("(?i)[, ]+number (?:"+nums[n-1]+"|"+n+")\\b[.,: ]*","\n"+n+". ");
            }
        }
        if (text.isEmpty()) text = raw.trim();
        // A snippet must match an entire utterance. Never interpret its contents as more commands.
        for (Map.Entry<String,String> e : snippets.entrySet()) {
            if (e.getKey().equalsIgnoreCase(text.replaceFirst("[.!?]$",""))) return e.getValue();
        }
        if (en && !text.isEmpty()) {
            if ("Lowercase".equals(style)) text = text.toLowerCase(Locale.ROOT);
            else text = text.substring(0,1).toUpperCase(Locale.ROOT) + text.substring(1);
            if ("Formal".equals(style)) {
                Matcher start = Pattern.compile("(?:[.!?]\\s+|\\n+)([a-z])").matcher(text);
                StringBuffer formal = new StringBuffer();
                while (start.find()) start.appendReplacement(formal,Matcher.quoteReplacement(start.group().toUpperCase(Locale.ROOT)));
                text=start.appendTail(formal).toString();
            }
            switch (style) {
                case "Casual": case "Lowercase": text = text.replaceFirst("(?<!\\.)\\.$",""); break;
                case "Excited":
                    text = text.replaceFirst("(?<!\\.)\\.$","");
                    if (text.matches("(?s).*[\\p{L}\\p{N})]$")) text += "!";
                    break;
                default:
                    if (text.matches("(?s).*[\\p{L}\\p{N})]$")) text += ".";
            }
        }
        // Longest match wins. Single pass prevents user-defined substitutions from chaining.
        if (words.isEmpty()) return text;
        Map<String,String> byKey = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        byKey.putAll(words);
        List<String> keys = new ArrayList<>(byKey.keySet());
        keys.removeIf(String::isEmpty);
        if (keys.isEmpty()) return text;
        keys.sort(Comparator.comparingInt(String::length).reversed());
        StringJoiner choices = new StringJoiner("|");
        for (String key : keys) choices.add(Pattern.quote(key));
        Matcher m = Pattern.compile("(?<![\\p{L}\\p{N}_])(?:"+choices+")(?![\\p{L}\\p{N}_])",
                Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE).matcher(text);
        StringBuffer out = new StringBuffer();
        while (m.find()) m.appendReplacement(out,Matcher.quoteReplacement(byKey.getOrDefault(m.group(),m.group())));
        return m.appendTail(out).toString();
    }
}
