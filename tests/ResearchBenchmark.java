package ir.parspack.sms;
/** Separately authored synthetic fixtures, after the new profiles were frozen. */
public class ResearchBenchmark {
  static final String[] EXTRA={
    "کارت بانکی رو جا گذاشتم، میشه هزینه سفارش رو فعلا شما پرداخت کنی؟ شنبه حساب میکنم.",
    "بابا گفت بلیت قطار برای دوشنبه گیر نمیاد و باید از مسافرت منصرف بشیم.",
    "این کت رو از کجا گرفتی؟ رنگش خیلی بهم میاد، میخوام یه دونه مثل همین بخرم.",
    "دیروز تا اومدم برنج رو دم کنم برق رفت. مجبور شدم برای بچه‌ها غذا سفارش بدم.",
    "لطف میکنی گلدون های کنار پنجره رو آب بدی؟ ما سه روز دیگه از سفر برمیگردیم.",
    "به علت نقص فنی دستگاه، عملیات اندازه‌گیری متوقف گردید و ادامه آزمایش به هفته آینده موکول شد.",
    "مستندات مالی شامل فاکتورها و رسیدهای بانکی باید حداکثر تا پایان ماه تحویل واحد حسابداری گردد.",
    "در صورت مشاهده نشتی در مسیر لوله‌کشی، شیر اصلی را بسته و مراتب را به مسئول نگهداری اطلاع دهید.",
    "پیشنهاد می‌کنم ابتدا دمای محیط ثبت شود تا بتوانیم اختلاف نتایج دو آزمایش را دقیق‌تر تحلیل کنیم.",
    "The concert starts at half past six, so let's meet outside the station at five.",
    "Would you mind feeding the cat while I am visiting my sister? The food is in the cupboard.",
    "My wallet fell out of my jacket somewhere between the parking lot and the bakery.",
    "The invoice includes a separate charge for delivery; I don't think that was part of the agreement.",
    "We need to replace the damaged sensor before collecting the next set of measurements.",
    "Please submit the completed form to the office by Friday and keep the original receipt.",
    "سرور backup-02 ساعت 09:45 ریست شد؛ خروجی journalctl رو توی ticket جدید بذار.",
    "https://example.net/docs/guide?lang=fa&section=installation&version=2.2.0",
    "{\"sensor\":\"A-17\",\"temperature\":24.75,\"humidity\":53,\"valid\":true}",
    "G7$k2vP!a91QmZ8x#U4n", "  عربی: ك ي فارسی: ک ی\t👨‍👩‍👧‍👦\n日本語 Café\r\n  "
  };
  public static void main(String[] args)throws Exception{
    System.out.println("case,source_utf16,source_sms,method,payload_bytes,fa_chars,en_chars,fa_encrypted_chars,en_encrypted_chars,fa_sms,en_sms,fa_encrypted_sms,en_encrypted_sms");
    for(int i=0;i<EXTRA.length;i++)FinalBenchmark.run("fresh-"+(i+1),EXTRA[i]);
  }
}
