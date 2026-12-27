# JHAS

Supported Java version: 21

## Java Setup

For Debian Bookworm:

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 21.0.4-tem
source "$HOME/.sdkman/bin/sdkman-init.sh"
java --version
```

## Repository Setup

Clone the repository:

```bash
git clone git@github.com:MMrFalcon/JHAS.git
```

Or update an existing checkout:

```bash
git rollback
git pull
```

Create the application user:

```bash
sudo useradd jhas
sudo passwd jhas
```

## Run backend tests from Windows with Docker in WSL 2

Use [test-wsl.cmd](test-wsl.cmd) when Docker Engine runs inside your default
WSL distribution. The script runs the Maven Wrapper and JDK inside WSL so
Testcontainers can access `/var/run/docker.sock` and start a separate MongoDB
container for the integration tests.

### Prerequisites

- Start Docker Engine in the default WSL 2 distribution.
- Install JDK 21 in that distribution. Set `JAVA_HOME` or make `java` and
  `javac` available on `PATH`. If `JAVA_HOME` is unset, the script checks
  `~/.jdks/temurin-21` before using `PATH`.

Open PowerShell in the repository root, either in Windows or in the IntelliJ
IDEA terminal. Check that the distribution marked with `*` runs Docker and
that `docker version` prints both the client and server sections.

```powershell
wsl.exe --list --verbose
wsl.exe --exec docker version
```

### Run the tests

Choose one command. The script forwards additional arguments to Maven.

```powershell
# Run all backend tests
.\test-wsl.cmd

# Run one integration test class
.\test-wsl.cmd "-Dtest=SensorActionControllerIntegrationTest"

# Run one test method
.\test-wsl.cmd "-Dtest=SensorActionControllerIntegrationTest#shouldExecuteSensorAction_withSuccessAction"
```

Maven writes the test reports to `target/surefire-reports/`. The script
returns Maven's exit code to PowerShell.

If IntelliJ reports `Could not find a valid Docker environment`, check which
JDK the JUnit configuration uses. A Windows JVM cannot access the Linux
socket directly. Run the script from the PowerShell terminal or run
`sh ./mvnw test` inside WSL with JDK 21 configured.

## Backend Build

```bash
mvn clean package -DskipTests=true
cd target/
sudo mv *.jar app.jar
```

The `falcon` user must be used for `systemctl`.

```bash
sudo chmod 500 app.jar
```

## Client-Side App

Go to the application folder:

```bash
cd path/to/app
npm install
npm run ng build --prod
```

The Raspberry Pi with 2 GB of RAM could not handle the build. The whole system froze, so it is better to build the application elsewhere and copy the files to the Raspberry Pi.

Copy the contents of the `dist` folder to `/var/www/html/jhas`:

```bash
sudo cp -R /mnt/cloud/drive/jhas_compiled/jhas /var/www/html/
cd /var/www/html/jhas/browser
```

Create or edit the `.htaccess` file:

```bash
sudo nano .htaccess
```

```apache
<IfModule mod_rewrite.c>
RewriteEngine On
RewriteBase /
RewriteRule ^index\.html$ - [L]
RewriteCond %{REQUEST_FILENAME} !-f
RewriteCond %{REQUEST_FILENAME} !-d
RewriteRule . /index.html [L]
</IfModule>
```

Update ownership:

```bash
sudo chown -R www-data:www-data .
```

Edit Apache ports:

```bash
sudo nano /etc/apache2/ports.conf
```

```apache
Listen 4200
```

Create or edit the Apache site configuration:

```bash
cd /etc/apache2/sites-available
sudo nano jhas.conf
```

```apache
<VirtualHost *:4200>
ServerName 192.168.0.2:4200
ServerAlias 192.168.0.2:4200

        ServerAdmin webmaster@localhost
        DocumentRoot /var/www/html/jhas/browser

        <Directory /var/www/html/jhas/browser>
          Options Indexes FollowSymLinks
          AllowOverride All
          Require all granted
        </Directory>

        ErrorLog ${APACHE_LOG_DIR}/error.log
        CustomLog ${APACHE_LOG_DIR}/access.log combined

</VirtualHost>

# vim: syntax=apache ts=4 sw=4 sts=4 sr noet
```

Enable the site and reload Apache:

```bash
sudo a2ensite jhas
sudo systemctl reload apache2
```

Allow access from the local network:

```bash
sudo ufw allow from 192.168.0.0/24 to any port 4200 comment 'JHAS angular'
```
