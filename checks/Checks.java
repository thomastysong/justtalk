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
