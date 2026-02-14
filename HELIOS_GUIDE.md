# Helios Deployment Guide

Bu kılavuz, bilgisayarınızı yeni açtığınızda projenizi Helios sunucusunda **sıfırdan** nasıl çalıştıracağınızı adım adım anlatır.

## Ön Hazırlık
*   **VPN:** Eğer okul dışındaysanız Cisco AnyConnect ile VPN'e bağlanın.
*   **Araçlar:** Terminal (PowerShell/CMD) ve WinSCP hazır olsun.

---

## 1. Projeyi Derleme (Local)
Önce yerel bilgisayarınızda projenin son halini paketleyelim.

1.  **Frontend'i Derle:**
    ```powershell
    cd frontend
    npm run build
    ```
2.  **Dosyaları Taşı:**
    `frontend/dist` klasörünün içindeki **tüm dosyaları** kopyalayın ve `backend/src/main/webapp/` içine yapıştırın.
3.  **WAR Dosyasını Oluştur:**
    Ana dizine (`pom.xml` yanına) dönüp:
    ```powershell
    mvn clean package
    ```
    *(Sonuç: `target` klasöründe `lab-jsf-app.war` oluşacak)*

---

## 2. Sunucuyu Başlatma (Helios)
Helios sunucusuna bağlanıp WildFly'ı başlatalım.

1.  **Terminalden Bağlan:**
    ```bash
    ssh -p 2222 s408078@helios.cs.ifmo.ru
    ```
2.  **Temizlik Yap (Önlem):**
    ```bash
    pkill -u s408078 -f java
    rm -rf ~/wildfly/standalone/tmp/*
    rm -rf ~/wildfly/standalone/data/*
    ```
3.  **Sunucuyu Başlat:**
    ```bash
    cd ~/wildfly/bin
    ./standalone.sh -Djboss.socket.binding.port-offset=15000
    ```
    *(Yazılar akıp durduğunda terminali **kapatmayın**, açık kalsın)*

---

## 3. Tünel Kurma (Local)
Sunucuya erişebilmek için yerel bilgisayarınızdan tünel açın.

1.  **Yeni Bir Terminal Açın** ve şunu girin:
    ```powershell
    ssh -L 24990:127.0.0.1:24990 -L 23080:127.0.0.1:23080 -p 2222 s408078@helios.cs.ifmo.ru
    ```
    *(Şifreyi girip bağlandıktan sonra bu pencereyi de **açık bırakın**)*

---

## 4. Dosyayı Yükleme (WinSCP)
1.  WinSCP ile Helios'a bağlanın.
2.  Yereldeki `target/lab-jsf-app.war` dosyasını bulun.
3.  Helios'ta `~/WebProgramming/wildfly-38.0.0.Final/standalone/deployments/` klasörüne sürükleyip bırakın.
4.  Birkaç saniye sonra `.war.deployed` dosyası oluştuğunu teyit edin.

---

## 5. Erişim ve Kanıt
Tarayıcınızı açın ve şu adrese gidin:

**[http://localhost:23080/lab-jsf-app](http://localhost:23080/lab-jsf-app)**

### Kanıt (Proof of Work)
Projenin Helios'ta çalıştığını kanıtlamak için:
1.  Siteye giriş yapın.
2.  Bir nokta ekleyin (Örn: X=1, Y=1, R=2).
3.  Helios terminalinde (sunucunun çalıştığı ekran) loglara bakın. Hibernate SQL çıktılarını (`insert into results...`) göreceksiniz.
4.  Ayrıca Helios terminalinde veritabanını kontrol edebilirsiniz:
    ```bash
    # Yeni bir terminal sekmesinde
    psql -h pg -d studs
    SELECT * FROM results ORDER BY id DESC;
    ```
    Bu sorgu, web sitesinden eklediğiniz son noktayı Helios veritabanından getirecektir.
