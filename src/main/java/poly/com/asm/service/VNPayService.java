package poly.com.asm.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.springframework.stereotype.Service;
import poly.com.asm.config.Config;

@Service
public class VNPayService {
    public String createPaymentUrl(long amount, String orderInfo, String ipAddress) {
        Map<String, String> vnp_Params = new TreeMap<>();
        vnp_Params.put("vnp_Version", "2.1.0");
        vnp_Params.put("vnp_Command", "pay");
        vnp_Params.put("vnp_TmnCode", Config.vnp_TmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount * 100));
        vnp_Params.put("vnp_CurrCode", "VND");
        vnp_Params.put("vnp_TxnRef", Config.getRandomNumber(8));
        vnp_Params.put("vnp_OrderInfo", orderInfo);
        vnp_Params.put("vnp_OrderType", "other");
        vnp_Params.put("vnp_Locale", "vn");
        vnp_Params.put("vnp_ReturnUrl", Config.vnp_ReturnUrl);
        vnp_Params.put("vnp_IpAddr", ipAddress);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        vnp_Params.put("vnp_CreateDate", formatter.format(cld.getTime()));
        cld.add(Calendar.MINUTE, 15);
        vnp_Params.put("vnp_ExpireDate", formatter.format(cld.getTime()));

        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator<Map.Entry<String, String>> itr = vnp_Params.entrySet().iterator();
        while (itr.hasNext()) {
            Map.Entry<String, String> entry = itr.next();
            try {
                // ĐỒNG BỘ: Cả Hash và Query đều Encode bằng UTF-8
                String k = URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8.toString());
                String v = URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.toString());
                hashData.append(k).append('=').append(v);
                query.append(k).append('=').append(v);
                if (itr.hasNext()) { query.append('&'); hashData.append('&'); }
            } catch (Exception e) {}
        }
        String vnp_SecureHash = Config.hmacSHA512(Config.secretKey, hashData.toString());
        return Config.vnp_PayUrl + "?" + query.toString() + "&vnp_SecureHash=" + vnp_SecureHash;
    }
}