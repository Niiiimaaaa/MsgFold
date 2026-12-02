package ir.parspack.sms;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.security.MessageDigest;
/** Offline evaluation only. The generated model has NO wire ID and is never loaded by the application. */
public class CorpusResearch {
    static List<String> read(Path file)throws Exception{
        LinkedHashSet<String> rows=new LinkedHashSet<>();
        for(String s:Files.readAllLines(file,StandardCharsets.UTF_8))if(!s.isEmpty()&&s.getBytes(StandardCharsets.UTF_8).length<=4096&&Codec.map(s.getBytes(StandardCharsets.UTF_8)).length<=4096)rows.add(s);
        return new ArrayList<>(rows);
    }
    static String digest(Path f)throws Exception{return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(f)));}
    public static void main(String[] args)throws Exception{
        if(args.length!=4)throw new IllegalArgumentException("Usage: CorpusResearch train.txt test.txt output-directory max-contexts");
        Path trainPath=Path.of(args[0]),testPath=Path.of(args[1]),out=Path.of(args[2]);int budget=Integer.parseInt(args[3]);Files.createDirectories(out);
        List<String> train=read(trainPath),test=read(testPath);Set<String> seen=new HashSet<>(train);
        int before=test.size();test.removeIf(seen::contains);if(train.isEmpty()||test.isEmpty())throw new IllegalArgumentException("Empty split or complete overlap");
        List<byte[]> mapped=new ArrayList<>();for(String s:train)mapped.add(Codec.map(s.getBytes(StandardCharsets.UTF_8)));
        long start=System.nanoTime();PpmText.ExternalModel model=PpmText.trainExternal(mapped,budget);long trainMs=(System.nanoTime()-start)/1_000_000;
        Path candidate=out.resolve("candidate-model.bin");try(java.io.OutputStream stream=Files.newOutputStream(candidate)){model.save(stream);}
        long nChars=0,nUtf8=0,base=0,candidateBytes=0,selected=0,baseFa=0,baseEn=0,trialFa=0,trialEn=0,baseFaSecure=0,baseEnSecure=0,trialFaSecure=0,trialEnSecure=0,improved=0;int idx=0;
        try(java.io.PrintWriter csv=new java.io.PrintWriter(Files.newBufferedWriter(out.resolve("heldout.csv"),StandardCharsets.UTF_8))){
            csv.println("row,codepoints,utf8,v3_bytes,external_bytes,selected_bytes,v3_fa_sms,trial_fa_sms,v3_en_sms,trial_en_sms,v3_fa_encrypted_sms,trial_fa_encrypted_sms,v3_en_encrypted_sms,trial_en_encrypted_sms");
            for(String s:test){byte[] raw=s.getBytes(StandardCharsets.UTF_8),input=Codec.map(raw),z=model.encode(input);if(!Arrays.equals(input,model.decode(z)))throw new AssertionError("external roundtrip");Codec.Packed p=Codec.packLimit(s,32);int a=p.data.length,b=z.length,c=Math.min(a,b);int chars=s.codePointCount(0,s.length());nChars+=chars;nUtf8+=raw.length;base+=a;candidateBytes+=b;selected+=c;if(c<a)improved++;
                // Hypothetical integration with equal one-byte method cost; no new wire format assigned.
                int[] x=V3Benchmark.metrics(p,false),y=V3Benchmark.metrics(new Codec.Packed(0,new byte[c]),false);
                baseFa+=x[5];baseEn+=x[6];trialFa+=y[5];trialEn+=y[6];baseFaSecure+=x[7];baseEnSecure+=x[8];trialFaSecure+=y[7];trialEnSecure+=y[8];
                csv.printf(Locale.ROOT,"%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",++idx,chars,raw.length,a,b,c,x[5],y[5],x[6],y[6],x[7],y[7],x[8],y[8]);
            }
        }
        String report=String.format(Locale.ROOT,"Research-only model (NOT part of v3 wire protocol)\nTrain SHA256: %s\nTest SHA256: %s\nUnique training rows: %d\nUnique held-out rows: %d\nExact cross-split duplicates removed: %d\nContexts: %d\nModel bytes: %d\nModel SHA256: %s\nTraining time ms: %d\nHeld-out Unicode code points: %d\nHeld-out UTF8 bytes: %d\nBaseline v3 payload bytes: %d\nExternal model alone bytes: %d\nAdaptive hypothetical payload bytes: %d\nImproved rows: %d\nBaseline bits/codepoint: %.4f\nHypothetical bits/codepoint: %.4f\nEstimated SMS Persian plain: %d -> %d\nEstimated SMS English plain: %d -> %d\nEstimated SMS Persian encrypted: %d -> %d\nEstimated SMS English encrypted: %d -> %d\nAll external payloads roundtripped; no source text in report.\n",digest(trainPath),digest(testPath),train.size(),test.size(),before-test.size(),model.contexts(),Files.size(candidate),digest(candidate),trainMs,nChars,nUtf8,base,candidateBytes,selected,improved,8.0*base/nChars,8.0*selected/nChars,baseFa,trialFa,baseEn,trialEn,baseFaSecure,trialFaSecure,baseEnSecure,trialEnSecure);
        Files.writeString(out.resolve("summary.txt"),report,StandardCharsets.UTF_8);System.out.print(report);
    }
}
