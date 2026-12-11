package vn.iotstar.vd3;

interface OtpDelivery {
    void send(String email, OtpToken.Purpose purpose, String code);
}
