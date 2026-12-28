# Política de Privacidad — KilnMark (`com.northfield.kilnmark`)

**Fecha de vigencia:** 28 de diciembre de 2026  
**Editor:** Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)  
**Contacto:** support@northfieldsoftware.co.uk  

## 1. Arquitectura Sin Conexión (Offline-First)
El explorador de ensayos de plata, el decodificador de diamantes de registro británico, el buscador de marcas de porcelana, el protector EPNS, la calculadora de reventa y la base de datos local Room de KilnMark funcionan 100% sin conexión en tu dispositivo, sin requerir inicio de sesión ni conexión a internet.

## 2. Acceso a Cámara y Fotos
- **Cámara (`android.permission.CAMERA`) y Selector de Fotos:** Se utilizan exclusivamente cuando capturas o seleccionas de forma explícita una fotografía macro de un contraste o marca para adjuntarla a un hallazgo local o ejecutar un análisis AI Macro opcional.
- Las fotos guardadas en tu registro local permanecen en tu dispositivo a menos que decidas exportarlas o compartirlas explícitamente.

## 3. Servicios Pro Opcionales (Firebase AI Logic y Cloud Sync)
- **Decodificación Macro Gemini 2.5 Flash (Pro):** Cuando inicias un escaneo macro en línea, solo la imagen macro seleccionada y la pista de texto opcional se envían mediante Firebase AI Logic para decodificar la marca. Las imágenes no se venden ni se utilizan para publicidad de terceros.
- **Google Sign-In y Cloud Firestore Vault Opcionales:** El inicio de sesión es estrictamente opcional en la configuración. Si se habilita, tus hallazgos guardados, listas de seguimiento y lotes de tasación se sincronizan exclusivamente bajo tu ID de usuario autenticado (`/users/{uid}/...`) en nuestra base de datos Cloud Firestore con inquilino aislado (`kiln-mark`).
- **Google Play Billing:** Las suscripciones y compras únicas se procesan directamente a través de Google Play. KilnMark no recopila ni almacena datos de tarjetas de pago.

## 4. Eliminación y Exportación de Datos
Puedes exportar todo tu registro local en cualquier momento mediante CSV, texto plano, PDF (Pro) o respaldo en JSON, eliminar registros individuales en la aplicación o contactar a `support@northfieldsoftware.co.uk` para solicitar la eliminación de registros sincronizados en la nube.
