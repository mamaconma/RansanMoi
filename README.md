# Rắn Săn Mồi V22

[Build và tải game](https://github.com/mamaconma/RansanMoi/actions/workflows/build-v22.yml)

## iOS – IPA chưa ký

Tải ZIP V22 đầy đủ vào thư mục gốc nhánh main. Có thể giữ tên `Ran_San_Moi_MultiPlatform_v22(6).zip` hoặc tên chuẩn `Ran_San_Moi_MultiPlatform_v22.zip`. Nếu có nhiều bản ZIP mang hậu tố, giữ một bản hoặc dùng tên chuẩn cho bản cần build.

Khi commit ZIP mới, workflow tự chạy iOS. Cũng có thể bấm Run workflow, chọn main và ios. Khi thành công tải **Ran-San-Moi-V22-iOS-IPA** tại Artifacts, giải nén để lấy `Ran-San-Moi-V22-unsigned.ipa`. Tự ký IPA sau khi tải. Không cần Apple Developer, certificate hoặc provisioning profile để build bản chưa ký.

## Android và Windows

Chọn android hoặc windows ở Run workflow. Chọn all để build cả ba. Khi chưa có ZIP đầy đủ, Android và Windows dùng mã nguồn đồng hành trong repository và icon thay thế. Hai bản đồng hành không có toàn bộ tính năng iOS. Không dùng chung save nhị phân. V20 và workflow cũ được giữ nguyên.
