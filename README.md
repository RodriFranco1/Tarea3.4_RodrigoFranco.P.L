## ¿Para qué sirve?
 
Es un servicio cliente-servidor con TCP que sirve para dos cosas: comprobar si una contraseña es fuerte y generar contraseñas aleatorias seguras. El servidor se queda abierto esperando clientes y el cliente te deja probar ambas funciones desde un menú por consola.
 
## ¿Cómo está hecho?
 
* **Servidor** (`ServidorClavesTCP.java`): escucha en el puerto `5100` y atiende a un cliente cada vez. Lee líneas de texto con `BufferedReader` y responde con `PrintWriter`. Sigue atendiendo al mismo cliente hasta que envía `FIN`, y después espera al siguiente.
* **Cliente** (`ClienteClavesTCP.java`): muestra un menú con tres opciones (evaluar, generar y salir), envía cada petición al servidor y muestra la respuesta.
* **Detalles técnicos**:
  * `EVALUAR` comprueba la longitud y las clases de caracteres: mayúscula, minúscula, dígito y símbolo.
  * `GENERAR` usa `SecureRandom` y garantiza al menos un carácter de cada clase, así que la contraseña siempre sale `FUERTE`.
  * Las contraseñas generadas incluyen símbolos (`!@#$%&*?+-_=`) porque el enunciado exige el símbolo especial.
  * Si el servidor no está en marcha, el cliente muestra un mensaje de error en lugar de cerrarse con una excepción.
