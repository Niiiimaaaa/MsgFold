package ir.parspack.sms;

import java.util.UUID;

/** Volatile operation state; no recipient, message, passphrase or history. All mutations synchronized. */
final class SmsSendState {
    static final int PENDING=0,SUBMITTED=1,SENT=2,FAILED=3,UNKNOWN=4,NOT_SUBMITTED=5;
    final String id=UUID.randomUUID().toString();
    final int[] sent,delivery,errors;
    final boolean reports;
    final long created;
    boolean stopped;
    SmsSendState(int n,boolean reports,long created){if(n<1||n>255)throw new IllegalArgumentException("parts");this.reports=reports;this.created=created;sent=new int[n];delivery=new int[n];errors=new int[n];}
    synchronized boolean safeToClearPendingMarker(){int n=0;for(int s:sent){if(s==PENDING||s==SUBMITTED||s==UNKNOWN)return false;if(s==SENT)n++;}return n==0||n==sent.length;}
    synchronized boolean active(){for(int s:sent)if(s==PENDING||s==SUBMITTED)return true;return false;}
    synchronized void mark(int i,int v){if(v!=SUBMITTED||stopped||sent[i]!=PENDING)throw new IllegalStateException("invalid submission");sent[i]=v;}
    synchronized void sentResult(int i,boolean success,int error){if(i<0||i>=sent.length)return;if(sent[i]==SUBMITTED||sent[i]==UNKNOWN){sent[i]=success?SENT:FAILED;errors[i]=success?0:error;}}
    synchronized void deliveryResult(int i,int result){if(!reports||i<0||i>=sent.length||sent[i]==PENDING||sent[i]==NOT_SUBMITTED)return;if(result==1||result==2){if(delivery[i]!=1)delivery[i]=result;}}
    synchronized void stop(){stopped=true;for(int i=0;i<sent.length;i++)if(sent[i]==PENDING)sent[i]=NOT_SUBMITTED;}
    synchronized void expire(){for(int i=0;i<sent.length;i++)if(sent[i]==SUBMITTED)sent[i]=UNKNOWN;stop();}
    synchronized int[] sent(){return sent.clone();}
    synchronized int[] delivery(){return delivery.clone();}
    synchronized int[] errors(){return errors.clone();}
}
