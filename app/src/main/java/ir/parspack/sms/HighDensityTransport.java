package ir.parspack.sms;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.zip.CRC32;

/** Experimental transport revision 1. Prefixes frozen only within this private preview. No crypto changes. */
final class HighDensityTransport {
    static final char ULTRA='⠁', HYBRID='۱', NEXT_ULTRA='⠂', NEXT_HYBRID='۲';
    static final String F=Codec.ALPHABET+"۰۱۲۳۴۵۶۷۸۹", D=SmsTariffEngine.SCORED_ASCII;
    static final String B;
    static {StringBuilder b=new StringBuilder();for(int i=1;i<=255;i++)b.append((char)(0x2800+i));B=b.toString();}
    static final String[] GROUP={B,D,F};
    static final int MAX_FRAME=Codec.MAX_BYTES+40,MAX_CHARS=161000;
    // DP counts completions with remaining score requirement and remaining gate requirement.
    private static final BigInteger[][][] C=new BigInteger[71][15][2];
    private static final BigInteger[] U=new BigInteger[71];
    static {U[0]=BigInteger.ONE;for(int i=1;i<=70;i++)U[i]=U[i-1].multiply(BigInteger.valueOf(255));
        for(int n=0;n<=70;n++)for(int k=0;k<=14;k++)for(int f=0;f<=1;f++){
            if(n==0){C[n][k][f]=k==0&&f==0?BigInteger.ONE:BigInteger.ZERO;continue;}
            BigInteger v=BigInteger.ZERO;for(int g=0;g<3;g++)v=v.add(C[n-1][Math.max(0,k-(g==0?0:1))][g==2?0:f].multiply(BigInteger.valueOf(GROUP[g].length())));C[n][k][f]=v;
        }
    }
    static BigInteger count(boolean hybrid,int n,boolean first){int r=n-(first?1:0);if(r<0)return BigInteger.ZERO;return hybrid?C[r][Math.max(0,n/5-(first?1:0))][first?0:1]:U[r];}
    static int capacity(boolean hybrid,int n,boolean first){return Math.max(0,(count(hybrid,n,first).bitLength()-1)/8);}
    static int length(int frameBytes,boolean hybrid){return length(frameBytes,hybrid,false);}
    static int length(int frameBytes,boolean hybrid,boolean nextFormat){if(frameBytes<1||frameBytes>MAX_FRAME)throw new IllegalArgumentException("Frame size");int remaining=frameBytes+(nextFormat?0:4);if(remaining<=capacity(hybrid,70,true))return minLength(hybrid,remaining,true,70);int n=67;remaining-=capacity(hybrid,67,true);int next=capacity(hybrid,67,false);while(remaining>next){n+=67;remaining-=next;}n+=minLength(hybrid,remaining,false,67);if(n<=70)throw new IllegalStateException("Ambiguous segment alignment");return n;}
    private static int minLength(boolean h,int bytes,boolean first,int max){for(int n=1;n<=max;n++)if(capacity(h,n,first)>=bytes)return n;throw new IllegalArgumentException("Too large");}
    private static BigInteger offset(boolean h,int n,boolean first,int bytes){BigInteger x=BigInteger.ZERO;for(int i=capacity(h,n-1,first)+1;i<bytes;i++)x=x.add(BigInteger.ONE.shiftLeft(8*i));return x;}
    private static String block(byte[] a,boolean h,int n,boolean first,boolean last){BigInteger v=new BigInteger(1,a);if(last)v=v.add(offset(h,n,first,a.length));StringBuilder out=new StringBuilder(n);if(first)out.append(h?HYBRID:ULTRA);int r=n-out.length();if(!h){char[] b=new char[r];for(int i=r-1;i>=0;i--){BigInteger[] qr=v.divideAndRemainder(BigInteger.valueOf(255));b[i]=B.charAt(qr[1].intValue());v=qr[0];}if(v.signum()!=0)throw new IllegalArgumentException("Overflow");return out.append(b).toString();}
        int k=Math.max(0,n/5-(first?1:0)),f=first?0:1;
        while(r>0){r--;boolean found=false;for(int g=0;g<3;g++){int nk=Math.max(0,k-(g==0?0:1)),nf=g==2?0:f;BigInteger q=C[r][nk][nf],total=q.multiply(BigInteger.valueOf(GROUP[g].length()));if(v.compareTo(total)>=0){v=v.subtract(total);continue;}BigInteger[] qr=v.divideAndRemainder(q); // v < q * group size, so quotient fits int (Android API 26).
        out.append(GROUP[g].charAt(qr[0].intValue()));v=qr[1];k=nk;f=nf;found=true;break;}if(!found)throw new IllegalArgumentException("Rank overflow");}return out.toString();}
    private static byte[] unBlock(String s,boolean h,boolean first,boolean last){int n=s.length(),r=n-(first?1:0),k=Math.max(0,n/5-(first?1:0)),f=first?0:1;BigInteger v=BigInteger.ZERO;for(int i=first?1:0;i<n;i++){char ch=s.charAt(i);r--;if(!h){int d=B.indexOf(ch);if(d<0)throw new IllegalArgumentException("Ultra symbol");v=v.multiply(BigInteger.valueOf(255)).add(BigInteger.valueOf(d));continue;}boolean found=false;for(int g=0;g<3;g++){int nk=Math.max(0,k-(g==0?0:1)),nf=g==2?0:f,d=GROUP[g].indexOf(ch);BigInteger q=C[r][nk][nf];if(d<0){v=v.add(q.multiply(BigInteger.valueOf(GROUP[g].length())));continue;}if(q.signum()==0)throw new IllegalArgumentException("Hybrid constraint");v=v.add(q.multiply(BigInteger.valueOf(d)));k=nk;f=nf;found=true;break;}if(!found)throw new IllegalArgumentException("Hybrid symbol");}int size=capacity(h,n,first);if(last){int lo=capacity(h,n-1,first)+1;boolean ok=false;for(int i=lo;i<=size;i++){BigInteger q=BigInteger.ONE.shiftLeft(8*i);if(v.compareTo(q)<0){size=i;ok=true;break;}v=v.subtract(q);}if(!ok)throw new IllegalArgumentException("Tail rank");}if(size<1||v.bitLength()>size*8||h&&(k!=0||f!=0))throw new IllegalArgumentException("Noncanonical rank");byte[] b=v.toByteArray(),a=new byte[size];System.arraycopy(b,Math.max(0,b.length-size),a,Math.max(0,size-b.length),Math.min(size,b.length));return a;}
    private static long checksum(byte[] a,int n){CRC32 crc=new CRC32();crc.update(a,0,n);return crc.getValue();}
    static String encode(byte[] frame,boolean hybrid){return encode(frame,hybrid,false);}
    static String encode(byte[] frame,boolean hybrid,boolean nextFormat){if(nextFormat&&!NextFrame.isNext(frame))throw new IllegalArgumentException("Invalid next frame");int chars=length(frame.length,hybrid,nextFormat);byte[] a=nextFormat?frame:Arrays.copyOf(frame,frame.length+4);if(!nextFormat){long crc=checksum(frame,frame.length);for(int i=0;i<4;i++)a[frame.length+i]=(byte)(crc>>>(24-i*8));}StringBuilder out=new StringBuilder(chars);int pos=0;boolean first=true;while(out.length()<chars){int n=Math.min(chars-out.length(),chars<=70?70:67);boolean last=out.length()+n==chars;int size=last?a.length-pos:capacity(hybrid,n,first);out.append(block(Arrays.copyOfRange(a,pos,pos+size),hybrid,n,first,last));pos+=size;first=false;}if(pos!=a.length)throw new IllegalStateException("Length mismatch");if(nextFormat)out.setCharAt(0,hybrid?NEXT_HYBRID:NEXT_ULTRA);return out.toString();}
    static byte[] decode(String s){if(s.length()<2||s.length()>MAX_CHARS)throw new IllegalArgumentException("Transport size");boolean nextFormat=s.charAt(0)==NEXT_HYBRID||s.charAt(0)==NEXT_ULTRA;boolean h=s.charAt(0)==HYBRID||s.charAt(0)==NEXT_HYBRID;if(!h&&s.charAt(0)!=ULTRA&&s.charAt(0)!=NEXT_ULTRA)throw new IllegalArgumentException("Transport prefix");ByteArrayOutputStream out=new ByteArrayOutputStream();int cap=s.length()<=70?70:67;for(int p=0;p<s.length();p+=cap){byte[] a=unBlock(s.substring(p,Math.min(p+cap,s.length())),h,p==0,p+cap>=s.length());if(out.size()+a.length>MAX_FRAME+4)throw new IllegalArgumentException("Frame too large");out.write(a,0,a.length);}byte[] a=out.toByteArray();if(nextFormat){if(!NextFrame.isNext(a)||!encode(a,h,true).equals(s))throw new IllegalArgumentException("Noncanonical next transport");return a;}if(a.length<5)throw new IllegalArgumentException("Missing checksum");int n=a.length-4;long crc=0;for(int i=n;i<a.length;i++)crc=(crc<<8)|(a[i]&255);if(crc!=checksum(a,n))throw new IllegalArgumentException("Transport checksum");byte[] frame=Arrays.copyOf(a,n);if(!encode(frame,h).equals(s))throw new IllegalArgumentException("Noncanonical transport");return frame;}
}
