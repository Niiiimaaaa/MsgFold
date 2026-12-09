package ir.parspack.sms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/** Android-independent, immutable snapshot. Never mutates original content. */
final class SmsSendPlan {
    final String text; final List<String> parts; final boolean split, numbered; final long cost;
    final int codePoints;
    private SmsSendPlan(String text,List<String> parts,boolean split,boolean numbered,SmsTariffEngine.Profile tariff){
        this.text=text; this.parts=Collections.unmodifiableList(new ArrayList<>(parts));this.split=split;this.numbered=numbered;
        codePoints=text.codePointCount(0,text.length());long sum=0;
        for(String p:parts)sum+=new SmsTariffEngine.Segment(p,0,p.length(),p.length(),tariff).cost;
        cost=sum;
    }
    static List<String> exact(String text,Function<String,List<String>> divide){
        List<String> p=divide.apply(text);if(p==null||p.isEmpty()||p.size()>255)throw new IllegalArgumentException("segments");
        StringBuilder b=new StringBuilder();for(String s:p){if(s==null||s.isEmpty())throw new IllegalArgumentException("empty segment");b.append(s);}
        if(!text.contentEquals(b))throw new IllegalArgumentException("text changed");return p;
    }
    static SmsSendPlan concat(String text,Function<String,List<String>> divide,SmsTariffEngine.Profile t){
        if(text.isEmpty())throw new IllegalArgumentException("empty");return new SmsSendPlan(text,exact(text,divide),false,false,t);
    }
    static SmsSendPlan split(String text,boolean numbered,List<Integer> boundaries,Function<String,List<String>> divide,SmsTariffEngine.Profile t){
        if(text.isEmpty()||boundaries.isEmpty()||boundaries.get(boundaries.size()-1)!=text.length())throw new IllegalArgumentException("boundaries");
        int guess=1;
        for(int iter=0;iter<8;iter++){
            ArrayList<String> result=new ArrayList<>();StringBuilder joined=new StringBuilder();int start=0,bi=0;
            while(start<text.length()){
                if(Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();
                String prefix=numbered?(result.size()+1)+"/"+guess+" - ":"";
                int best=-1,bestIndex=-1;
                // At most 160 UTF-16 units can fit a single ordinary SMS. Check actual divider.
                for(int j=bi;j<boundaries.size();j++){
                    int end=boundaries.get(j);if(end<=start)throw new IllegalArgumentException("boundary order");
                    if(end-start+prefix.length()>160)break;
                    String s=prefix+text.substring(start,end);
                    if(exact(s,divide).size()!=1)break;
                    best=end;bestIndex=j;
                }
                if(best<0)throw new IllegalArgumentException("grapheme too long");
                String body=text.substring(start,best);joined.append(body);result.add(prefix+body);
                if(result.size()>255)throw new IllegalArgumentException("segments");start=best;bi=bestIndex+1;
            }
            if(!text.contentEquals(joined))throw new IllegalArgumentException("text changed");
            if(!numbered||result.size()==guess)return new SmsSendPlan(text,result,true,numbered,t);
            guess=result.size();
        }
        throw new IllegalArgumentException("numbering did not converge");
    }
    static String destination(String input){
        StringBuilder b=new StringBuilder();for(int i=0;i<input.length();){int c=input.codePointAt(i);i+=Character.charCount(c);
            if(c>='0'&&c<='9')b.append((char)c);else if(c>=0x6f0&&c<=0x6f9)b.append((char)('0'+c-0x6f0));else if(c>=0x660&&c<=0x669)b.append((char)('0'+c-0x660));
            else if(c=='+'&&b.length()==0)b.append('+');else if(Character.isWhitespace(c)||Character.isSpaceChar(c)||c=='-'||c=='('||c==')'||c==0x200e||c==0x200f||(c>=0x202a&&c<=0x202e)||(c>=0x2066&&c<=0x2069))continue;else throw new IllegalArgumentException("number");}
        String n=b.toString();if(!n.matches("\\+?[0-9]{3,15}"))throw new IllegalArgumentException("number");return n;
    }
}
