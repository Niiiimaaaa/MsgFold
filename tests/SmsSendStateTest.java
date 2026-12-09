package ir.parspack.sms;
import java.util.Arrays;
public final class SmsSendStateTest {
 private static void equal(int[] a,int... b){if(!Arrays.equals(a,b))throw new AssertionError(Arrays.toString(a));}
 public static void main(String[] args){
  SmsSendState a=new SmsSendState(3,true,0);a.sentResult(2,true,0);equal(a.sent(),0,0,0);a.mark(0,1);a.sentResult(0,true,-1);a.sentResult(0,false,4);equal(a.sent(),2,0,0);a.deliveryResult(0,2);a.deliveryResult(0,1);a.deliveryResult(0,2);equal(a.delivery(),1,0,0);a.mark(1,1);a.sentResult(1,false,5);a.stop();equal(a.sent(),2,3,5);equal(a.errors(),0,5,0);if(a.active())throw new AssertionError();try{a.mark(2,1);throw new AssertionError();}catch(IllegalStateException expected){}
  SmsSendState b=new SmsSendState(3,false,0);b.mark(0,1);b.mark(1,1);b.expire();equal(b.sent(),4,4,5);b.sentResult(0,true,-1);equal(b.sent(),2,4,5);b.deliveryResult(0,1);equal(b.delivery(),0,0,0);if(b.active())throw new AssertionError();
  SmsSendState c=new SmsSendState(1,true,0);c.mark(0,1);c.stop();if(!c.active())throw new AssertionError();c.sentResult(0,true,-1);if(c.active())throw new AssertionError();
  if(a.safeToClearPendingMarker()||b.safeToClearPendingMarker()||!c.safeToClearPendingMarker())throw new AssertionError("partial/unknown marker");
  SmsSendState failed=new SmsSendState(2,true,0);failed.mark(0,1);if(failed.safeToClearPendingMarker())throw new AssertionError();failed.sentResult(0,false,2);failed.stop();if(!failed.safeToClearPendingMarker())throw new AssertionError("known total failure");
  SmsSendState notSent=new SmsSendState(2,false,0);notSent.stop();if(!notSent.safeToClearPendingMarker())throw new AssertionError("nothing submitted");
  System.out.println("PASS: pure SMS state tests: callbacks before submission ignored, duplicate callbacks ignored, stop prevents new submission, partial failure, delivery state, timeout and late callback, stop retains submitted part.");
 }
}
