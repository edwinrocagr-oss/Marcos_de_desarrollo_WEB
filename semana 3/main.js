document.getElementById('miFormulario').addEventListener('submit',function(event){
    event.preventDefault(); // evitar que se recargue la pagina

    //Limpiar mensaje de error
    document.getElementById('errorNombre').innerHTML = '';
    document.getElementById('errorEmail').innerHTML = '';
    document.getElementById('errorEdad').innerHTML = '';

    //Quitar bordes rojos
    document.getElementById('nombre').classList.remove('is-invalid');
    document.getElementById('email').classList.remove('is-invalid');
    document.getElementById('edad').classList.remove('is-invalid');

    let = formularioValido = true;

    //validar nombre no vacio
    const nombre = document.getElementById('nombre').value;
    if(nombre.trim()===''){
        document.getElementById('errorNombre').innerHTML = "<strong>El nombre es obligatorio</strong>";
        document.getElementById('nombre').classList.add('is-invalid');
        formularioValido = false;
    }
    //validar emal
    const email = document.getElementById('email').value;
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if(!emailRegex.test(email)){
        document.getElementById('errorEmail').innerHTML = "<strong>Ingrese un email Valido (ejemplo@correo.com)</strong>";
        document.getElementById('email').classList.add('is-invalid');
        formularioValido = false;
    }
    //validar edad
    const edad = document.getElementById('edad').value;
    if(edad === '' || edad < 18 || edad > 100){
        document.getElementById('errorEdad').innerHTML = "<strong>La edad debe ser entre 18 y 100 años</strong>";
        document.getElementById('edad').classList.add('is-invalid');
        formularioValido = false;
    }

    //Si todo es valido, mostrar el modal
    if(formularioValido){
        document.getElementById('mensajeExito').innerHTML = `Gracias ${nombre}, tu registro fue exitoso`
        //mostrar modal
        const modalExito = new bootstrap.Modal(document.getElementById('exitoModal'));
        modalExito.show();
        //Opcional: limpiar formularo
        document.getElementById('miFormulario').reset();
    }
})
