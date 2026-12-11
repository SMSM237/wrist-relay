# Wrist Ping

휴대폰에서 받은 알림 중 앱·채널·제목·본문 조건에 맞는 것만 골라 갤럭시 워치로 보냅니다. 워치에 어떤 알림이 도착하는지 예시 메시지로 먼저 확인할 수 있습니다.

| 알림 감지와 전달 | 권한과 연결 상태 |
|:---:|:---:|
| <img src="docs/screenshots/home.webp" alt="Wrist Ping의 새 알림 감지와 강한 워치 진동을 설정하는 홈 화면" width="292"> | <img src="docs/screenshots/settings.webp" alt="알림 접근과 앱 알림, 리스너 연결을 보여 주는 설정 화면" width="292"> |
| 새 알림을 감지해 전달 규칙을 만들고, 강한 워치 진동을 켜거나 끕니다. | 알림 접근·게시 권한과 연결 상태를 확인합니다. |

*휴대폰 화면은 Android 에뮬레이터에서 촬영한 0.3.1입니다. 0.3.2에서는 수신 테스트 대기 시간이 5초로 줄었고 기본 전달을 따로 시험할 수 있습니다.*

[휴대폰 APK · 0.3.2](https://github.com/SMSM237/wrist-ping/releases/download/v0.3.2/wrist-ping-phone-0.3.2.apk) · [워치 APK · 0.3.0](https://github.com/SMSM237/wrist-ping/releases/download/v0.3.2/wrist-ping-watch-0.3.0.apk) · [릴리스 노트](docs/release-0.3.2.md)

| 파일 | 설치 대상 | 용도 |
| --- | --- | --- |
| `wrist-ping-phone-0.3.2.apk` | Android 8.0 이상 휴대전화 | 앱 필터, 전달 규칙, 수신 테스트 |
| `wrist-ping-watch-0.3.0.apk` | Wear OS, API 30 이상 | 선택 사항. 워치 직접 전송과 두 번 길게 진동 |

이미 Wrist Ping 0.3.0 또는 0.3.1을 쓰고 있다면 휴대폰 APK를 덮어 설치하세요. 기존 Wrist Ping 워치 앱은 다시 설치할 필요가 없습니다. 구형 **Wrist Relay v0.2.0**과는 별도 앱으로 설치되며 규칙과 권한이 자동 이전되지 않습니다. 새 앱 설정 후 이전 앱의 알림 접근을 끄면 중복 전달을 피할 수 있습니다.

## 시작하기

1. 휴대폰에서 Wrist Ping의 **알림 접근**과 **알림 게시** 권한을 허용합니다.
2. 기본 전달을 쓸 때는 **Galaxy Wearable → 워치 설정 → 알림 → 앱 알림**에서 **Wrist Ping**을 켭니다. 기존 Wrist Relay 항목과 다릅니다.
3. Wrist Ping에서 **새 알림 감지**를 누른 뒤 원하는 원본 알림을 발생시킵니다. 새로 감지한 알림에서 채널, 제목, 본문으로 조건을 지정할 수 있습니다.
4. **5초 후 테스트 알림 보내기**를 누릅니다. 기본 전달 테스트 중에는 필요에 따라 휴대폰을 잠급니다. 워치에서 수신을 확인한 뒤 규칙을 저장합니다.

## 두 가지 전달 방식

- **기본 전달:** 휴대폰 알림을 Galaxy Wearable이 워치로 전달합니다. 별도 워치 APK가 필요 없습니다. 표시와 진동은 워치 및 Galaxy Wearable 설정에 따릅니다.
- **강한 워치 진동:** 동일 릴리스에 포함된 선택형 워치 APK를 설치하고 워치 앱에서 알림을 허용한 뒤, 휴대폰 앱 홈의 **강한 워치 진동**을 켭니다. 워치 앱은 두 번의 긴 진동을 요청합니다. 실제 강도는 기기와 시스템 설정에 따라 다릅니다. 워치 앱의 응답이 없으면 기본 전달로 전환합니다.

워치 APK는 Android SDK의 ADB로 설치할 수 있습니다. 워치의 개발자 옵션에서 무선 디버깅을 켜고, 화면에 표시되는 **페어링 포트**와 **디버그 포트**를 각각 사용합니다.

```sh
adb pair WATCH_IP:PAIR_PORT
adb connect WATCH_IP:DEBUG_PORT
adb -s WATCH_IP:DEBUG_PORT install -r wrist-ping-watch-0.3.0.apk
```

## 알림이 안 올 때

**Wrist Ping → 설정 → 워치 수신 테스트**에서 현재 전달 방식과 **기본 전달만 테스트**를 비교할 수 있습니다. 테스트는 실제 알림 원문이 아닌 예시 문구를 쓰며, 규칙이 없어도 실행됩니다. 휴대폰 게시, 직접 전송 응답, 기본 전달 전환을 구분해서 표시합니다. 워치의 응답은 앱이 알림을 게시했다는 뜻이며, 화면 표시나 진동까지 보증하지 않습니다. 휴대폰에서 알림이 보이는데 워치에서 누락된다면 [Samsung Galaxy Wearable 알림 안내](https://www.samsungsvc.co.kr/solution/4811257)를 참고하세요.

0.3.2는 Android 에뮬레이터에서 덮어 설치, 5초 카운트다운, 휴대폰 게시와 기본 전달 전환을 확인했습니다. 실제 갤럭시 워치 수신과 체감 진동은 미검증입니다.

## 개인정보와 빌드

계정, 자체 서버, 분석·광고 SDK를 사용하지 않습니다. 임시 감지 기록과 규칙은 휴대폰에서 암호화합니다. 직접 전달을 켜면 매칭된 알림의 제목·본문 일부가 Wear OS Data Layer를 통해 연결된 인접 워치에 전송됩니다. 자세한 내용은 [개인정보 처리](PRIVACY.md)와 [보안 설계](SECURITY.md)를 참고하세요.

JDK 17과 Android SDK API 36이 필요합니다.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :watch:assembleDebug :watch:testDebugUnitTest
```

직접 전달에는 휴대폰과 워치 빌드의 애플리케이션 ID 및 서명 인증서가 일치해야 합니다. 릴리스 서명 키와 비밀번호는 저장소에 넣지 마세요. Wanted Sans는 [SIL Open Font License 1.1](licenses/WantedSans-OFL.txt)로 포함했습니다.

## 개발자와 라이선스

개발자 **SMSM** · Copyright © 2026 SMSM. SMSM이 작성한 코드와 문서는 [MIT 라이선스](LICENSE)로 배포합니다. 소프트웨어의 사본이나 중요한 부분을 배포할 때는 저작권 고지와 라이선스 전문을 포함해 주세요. 포함된 Wanted Sans의 고지는 [폰트 라이선스](licenses/WantedSans-OFL.txt)에 있습니다.
