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
    /** A second day or time that opens a clause of its own is new information, not a correction. */
    private static String correct(String text, String type) {
        return text.replaceAll("(?iu)\\b(?:" + type + ")[, ]+(?:no[, ]+)?(?:actually|make that|i mean)[, ]+(" + type
            + ")(?!\\p{L})(?![, ]+(?:i|we|you|they|he|she|it|there)(?![\\p{L}\\p{N}]))","$1");
    }
    private static final String EDGE_BEFORE = "(?<![\\p{L}\\p{N}'’-])", EDGE_AFTER = "(?![\\p{L}\\p{N}'’-])";
    /** Words after which "period" or "colon" is a noun, and words that make the pair a term. */
    private static final Set<String> NOUN_BEFORE = new HashSet<>(Arrays.asList(
        "a","an","the","her","his","my","your","our","their","its","this","that","these","those","each","every","any",
        "no","some","one","first","second","third","last","next","same","whole","entire","long","short","brief",
        "trial","grace","time","class","rest","notice","waiting","cooling","probation","probationary","free","late",
        "missed","oxford","serial","extra","missing","of","per","which","what","whose","another","new","big","small",
        "transverse","ascending","descending","sigmoid","spastic","irritable","type","typed","word","say","says","said"));
    private static final Set<String> TERM_AFTER = new HashSet<>(Arrays.asList(
        "of","cancer","cancers","cleanse","surgery","screening","polyp","polyps","health","exam","tracker","pain",
        "pains","cramps","cramp","drama","piece","pieces","separated","delimited","splice","splices","key","keys",
        "character","characters","symbol","symbols","sign","signs"));
    /** Conversational sentences that need the word keep it. A command at the very start has nothing to punctuate. */
    private static String speak(String text) {
        StringBuilder names = new StringBuilder();
        for (String[] pair : MARKS) names.append(names.length()==0?"":"|").append('(').append(pair[0]).append(')');
        Matcher m = Pattern.compile("(?iu)" + EDGE_BEFORE + "(?:" + names + ")" + EDGE_AFTER).matcher(text);
        StringBuilder out = new StringBuilder();
        int from = 0;
        while (m.find()) {
            int which = 0;
            while (m.group(which+1)==null) which++;
            String mark = MARKS[which][1];
            boolean inline = mark.length()==1 && ".,;:?!".contains(mark);
            String head = out + text.substring(from,m.start());
            String lead = head.replaceFirst("[\\s,;:.!?]+$","");
            Matcher prev = Pattern.compile("(?u)([\\p{L}\\p{N}'’-]+)$").matcher(lead);
            Matcher next = Pattern.compile("(?u)^[\\s,]*([\\p{L}\\p{N}'’-]+)").matcher(text.substring(m.end()));
            String before = prev.find()?prev.group(1).toLowerCase(Locale.ROOT):"";
            String after = next.find()?next.group(1).toLowerCase(Locale.ROOT):"";
            boolean word = inline && lead.isEmpty() || NOUN_BEFORE.contains(before) && which>1
                || TERM_AFTER.contains(after) || which==1 && after.equals("of");
            if (word) continue;
            out.append(text,from,m.start());
            // The recogniser often adds its own mark beside a spoken one. Keep only ours.
            int keep = out.length();
            while (keep>0 && (out.charAt(keep-1)==' ' || inline && ",;:.!?".indexOf(out.charAt(keep-1))>=0)) keep--;
            out.setLength(keep);
            out.append(mark);
            from = m.end();
            if (inline) {
                while (from<text.length() && ",;:.!?".indexOf(text.charAt(from))>=0) from++;
                if (from<text.length() && text.charAt(from)!=' ' && text.charAt(from)!='\n') out.append(' ');
            }
        }
        return out.append(text.substring(from)).toString();
    }
    private static String plain(String phrase) {
        return phrase.replaceFirst("[.!?]$","").replaceAll("[-‐‑\\s]+"," ").trim();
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
    /** The saved text when the whole utterance is a snippet name, otherwise null. */
    /** Separates two insertions that land back to back. Reads nothing from the editor. */
    public static String continued(String previous, String value, String language) {
        if (previous.isEmpty()) return value;
        return spaced(value,previous.codePointBefore(previous.length()),-1,language);
    }
    public String snippet(String raw) {
        for (Map.Entry<String,String> e : snippets.entrySet())
            if (plain(e.getKey()).equalsIgnoreCase(plain(raw.trim()))) return e.getValue();
        return null;
    }
    public String render(String raw, String style, String language) {
        if ("Verbatim".equals(style)) return raw;
        String text = raw.trim();
        boolean en = language.equalsIgnoreCase("en") || language.toLowerCase(Locale.ROOT).startsWith("en-");
        if (en && fillers) {
            String clean = text.replaceAll("(?iu)"+EDGE_BEFORE+"(?:u+h+|u+m+|e+r+m+)"+EDGE_AFTER+"[, ]*","").trim();
            if (!clean.isEmpty()) text = clean;
        }
        if (en && repairs) text = correct(correct(text,CLOCK),DAY);
        if (en && commands) {
            text = speak(text);
            text = text.replaceAll(" *\\n *","\n").replace("( ","(").replaceAll(" +([,;:.!?])","$1").replaceAll(" +"," ").trim();
            if (text.matches("(?is)number (?:one|1)\\b.*\\bnumber (?:two|2)\\b.*")) {
                text = text.replaceFirst("(?i)^number (?:one|1)\\b[.,: ]*","1. ");
                String[] nums = {"one","two","three","four","five","six","seven","eight","nine","ten"};
                for (int n=2;n<=10;n++)
                    text = text.replaceAll("(?i)[, ]+number (?:"+nums[n-1]+"|"+n+")\\b[.,: ]*","\n"+n+". ");
            }
        }
        if (text.isEmpty()) text = raw.trim();
        // A snippet must match an entire utterance. Never interpret its contents as more commands.
        for (Map.Entry<String,String> e : snippets.entrySet()) {
            if (plain(e.getKey()).equalsIgnoreCase(plain(text))) return e.getValue();
        }
        if (en && !text.isEmpty()) {
            if ("Lowercase".equals(style)) text = text.toLowerCase(Locale.ROOT);
            else if (!text.split("[\\s.,;:!?]",2)[0].matches("(?u).*\\p{Lu}.*"))
                text = text.substring(0,1).toUpperCase(Locale.ROOT) + text.substring(1);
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
