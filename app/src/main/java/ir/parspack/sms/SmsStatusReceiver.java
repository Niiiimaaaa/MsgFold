package ir.parspack.sms;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsMessage;

/** No message body or recipient in callback intents or persistent storage. */
public final class SmsStatusReceiver extends BroadcastReceiver {
    private static SmsSendState current;
    static synchronized SmsSendState current(){return current;}
    static synchronized SmsSendState begin(int n,boolean delivery){if(current!=null&&current.active())throw new IllegalStateException("active");return current=new SmsSendState(n,delivery,android.os.SystemClock.elapsedRealtime());}
    @Override public void onReceive(Context context,Intent intent){
        SmsSendState s=current();if(s==null||intent==null||!s.id.equals(intent.getStringExtra("op")))return;
        int i=intent.getIntExtra("part",-1);if(i<0||i>=s.sent.length)return;
        if("ir.parspack.sms.SENT".equals(intent.getAction())){
            s.sentResult(i,getResultCode()==Activity.RESULT_OK,getResultCode());
        }else if("ir.parspack.sms.DELIVERY".equals(intent.getAction())){
            try{byte[] pdu=intent.getByteArrayExtra("pdu");String format=intent.getStringExtra("format");
                // Confirm only explicit 3GPP status 0, not every delivery callback.
                if(pdu!=null&&"3gpp".equals(format)){SmsMessage m=SmsMessage.createFromPdu(pdu,format);if(m!=null){int status=m.getStatus();if(status==0)s.deliveryResult(i,1);else if(status>=64&&status<=127)s.deliveryResult(i,2);}}
            }catch(RuntimeException ignored){}
        }
    }
}
