package ir.parspack.sms;
import java.io.*;
import java.security.*;
/** Frozen R1 statistical models. Never replace these assets under the same wire IDs. */
final class V4Models {
    private V4Models() {}
    private static SparseKnModel read(String name, String hash) {
        try (InputStream source=V4Models.class.getResourceAsStream("models/"+name)) {
            if(source==null)throw new IOException("Missing model "+name);
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=source.read(buf))!=-1){if(out.size()+n>2_000_000)throw new IOException("Model too large");out.write(buf,0,n);}
            byte[] data=out.toByteArray();md.update(data);
            StringBuilder hex=new StringBuilder();
            for(byte b:md.digest()) {hex.append(Character.forDigit((b>>>4)&15,16));hex.append(Character.forDigit(b&15,16));}
            if(!hash.equals(hex.toString()))throw new IOException("Model hash mismatch "+name);
            return SparseKnModel.load(new ByteArrayInputStream(data));
        } catch(IOException | NoSuchAlgorithmException e){throw new IllegalStateException("Invalid bundled model: "+name,e);}
    }
    private static final class Fa {static final SparseKnModel MODEL=read("fa-v4-r1.bin","d2ed5faa86510712e66d1de2f357bfc144c1b224ff628035e43b4171d567b680");}
    private static final class En {static final SparseKnModel MODEL=read("en-v4-r1.bin","333036f1fb156346f511f615e43857f18271dcec6420578c7f694023220e21eb");}
    static SparseKnModel get(int id){if(id==40)return Fa.MODEL;if(id==41)return En.MODEL;throw new IllegalArgumentException("Unknown model");}
}
