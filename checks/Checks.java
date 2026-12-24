package dev.justtalk;

import java.util.*;

final class Checks {
    static int passed;
    static void expect(Object got,Object wanted) {
        if (!Objects.equals(got,wanted)) throw new AssertionError("Got <"+got+">, wanted <"+wanted+">");
        passed++;
    }
    public static void main(String[] args) {
        Format f = new Format(Map.of("post grass","PostgreSQL","post","POST","jay tea","Just Talk","a dollar","$1"),
                Map.of("my signature","Best,\nAda"),true,true,true);
        expect(f.render("um meet at 4 pm, actually 3 pm","Natural","en-US"),"Meet at 3 pm.");
        expect(f.render("we ship Friday no actually Tuesday","Formal","en-GB"),"We ship Tuesday.");
        expect(f.render("um use post grass comma then jay tea","Natural","en-US"),"Use PostgreSQL, then Just Talk.");
        expect(f.render("first new paragraph next","Natural","en-US"),"First\n\nnext.");
        expect(f.render("my signature.","Formal","en-US"),"Best,\nAda");
        expect(f.render("use my signature","Formal","en-US"),"Use my signature.");
        expect(f.render("It is a dollar","Natural","en-US"),"It is $1.");
        expect(f.render("um jay tea","Verbatim","en-US"),"um jay tea");
        expect(f.render("uma bicicleta","Formal","pt-BR"),"uma bicicleta");
        expect(f.render("郵便局","Casual","ja-JP"),"郵便局");
        expect(f.render("postcard comma go","Casual","en-US"),"Postcard, go");
        expect(f.render("number one bananas number two apples","Natural","en-US"),"1. bananas\n2. apples.");
        expect(f.render("number one bananas number two apples","Formal","en-US"),"1. Bananas\n2. Apples.");
        expect(f.render("When question mark","Excited","en-US"),"When?");
        expect(f.render("Hi There.","Lowercase","en-US"),"hi there");
        expect(f.render("I actually care","Formal","en-US"),"I actually care.");
        expect(f.render("umbrella","Formal","en-US"),"Umbrella.");
        expect(new Format(Map.of(),Map.of(),false,false,false).render("um say comma","Natural","en-US"),"Um say comma.");
        expect(f.render("first new paragraph next","Formal","en-US"),"First\n\nNext.");
        expect(f.render("hello period this is next","Formal","en-US"),"Hello. This is next.");
        expect(f.render("I use PostgreSQL","Verbatim","en-US"),"I use PostgreSQL");
        expect(Format.spaced("hello",'a','b',"en-US")," hello ");
        expect(Format.spaced("Hello.",-1,' ',"en-US"),"Hello.");
        expect(Format.spaced("new",' ','.',"en-GB"),"new");
        expect(Format.spaced("駅",'空','港',"ja-JP"),"駅");
        expect(Format.spaced("next",'.',-1,"en-US")," next");
        // Command words used as ordinary words stay words.
        expect(f.render("She missed her period this month","Natural","en-US"),"She missed her period this month.");
        expect(f.render("He has colon cancer","Natural","en-US"),"He has colon cancer.");
        expect(f.render("add a comma after the name","Natural","en-US"),"Add a comma after the name.");
        expect(f.render("we opened a new line of credit","Natural","en-US"),"We opened a new line of credit.");
        expect(f.render("a period of rest helps","Natural","en-US"),"A period of rest helps.");
        expect(f.render("period","Natural","en-US"),"Period.");
        expect(f.render("it ends in a question mark","Natural","en-US"),"It ends in a question mark.");
        expect(f.render("first new line second","Natural","en-US"),"First\nsecond.");
        expect(f.render("dear team colon thanks","Natural","en-US"),"Dear team: thanks.");
        // Other default rules must not damage text.
        expect(f.render("We never close Friday, actually Sunday we do","Natural","en-US"),"We never close Friday, actually Sunday we do.");
        expect(f.render("One thing I like is that number two pencils work","Natural","en-US"),"One thing I like is that number two pencils work.");
        expect(f.render("Uh-huh","Natural","en-US"),"Uh-huh.");
        expect(f.render("Hello, comma, how are you?","Natural","en-US"),"Hello, how are you?");
        expect(f.render("Hello. Period. Next","Natural","en-US"),"Hello. Next.");
        expect(f.render("iPhone is good","Natural","en-US"),"iPhone is good.");
        expect(f.render("eBay period that is all","Formal","en-US"),"eBay. That is all.");
        expect(f.render("let's meet on Friday at the park","Natural","en-US"),"Let's meet on Friday at the park.");
        expect(f.render("I think, um, yes","Natural","en-US"),"I think, yes.");
        Format hyphen=new Format(Map.of(),Map.of("my sign-off","Best,\nAda"),true,true,true);
        expect(hyphen.render("my sign off","Natural","en-US"),"Best,\nAda");
        expect(hyphen.render("My sign-off.","Natural","en-US"),"Best,\nAda");
        expect(hyphen.snippet("my sign off"),"Best,\nAda");
        expect(hyphen.snippet("use my sign off"),null);
        expect(Format.continued("Hello there.","How are you.","en-US")," How are you.");
        expect(Format.continued("Hello\n","next","en-US"),"next");
        expect(Format.continued("駅","港","ja-JP"),"港");
        for (String id : new String[]{"com.squareup.cash","com.phonepe.app","proton.android.pass","com.google.android.apps.walletnfcrel",
                "com.samsung.android.spay","com.revolut.revolut","com.transferwise.android","com.x8bit.bitwarden","com.agilebits.onepassword",
                "com.authy.authy","com.binance.dev","net.one97.paytm","com.chase.sig.android","com.schwab.mobile","com.americanexpress.android.acctsvcs.us"})
            expect(Guard.restricted(id),true);
        for (String id : new String[]{"org.example.notes","com.whatsapp","org.foodbank.volunteers","com.shop.purchases","com.google.android.keep",
                "com.Slack","org.telegram.messenger","com.google.android.apps.docs","com.display.replay"})
            expect(Guard.restricted(id),false);
        String notes="org.example.notes";
        expect(Guard.eligible(notes,true,true,false,false),true);
        expect(Guard.eligible(notes,false,true,false,false),false);
        expect(Guard.eligible(notes,true,false,false,false),false);
        expect(Guard.eligible(notes,true,true,false,true),false);
        expect(Guard.eligible(notes,true,true,true,false),false);
        expect(Guard.eligible("com.example.bank",true,true,false,false),false);
        expect(Guard.eligible("com.bitwarden",true,true,false,false),false);
        Guard g = new Guard();
        g.begin(notes);
        expect(g.take(notes,true,true),true);
        expect(g.take(notes,true,true),false);
        g.begin(notes); g.focusChanged();
        expect(g.take(notes,true,true),false);
        g.begin(notes); expect(g.take("org.example.chat",true,true),false);
        g.begin(notes); expect(g.take(notes,false,true),false);
        g.begin(notes); expect(g.take(notes,true,false),false);
        g.begin(notes); g.cancel(); expect(g.take(notes,true,true),false);
        System.out.println(passed+" checks passed");
    }
}
