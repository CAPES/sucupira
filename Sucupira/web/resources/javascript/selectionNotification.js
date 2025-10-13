function getSelectedText(){
	if (window.getSelection) {
        return window.getSelection().toString();
    } else if (document.selection) {
        return document.selection.createRange().text;
    }
    return '';
}

function alertSelecao(){
	var text=getSelectedText();
    if (text!='') alert("Este conteúdo deve ser tratado com absoluta reserva, não podendo ser divulgado ou repassado a terceiros não autorizados.");
}

function registraAlertSelecaoClasse(classe){
	var elements = document.getElementsByClassName(classe);
	for (var i = 0; i < elements.length; i++) {
		elements[i].addEventListener('mouseup', () => { alertSelecao(); });
	}
}

function registraBlockSelecaoClasse(classe){
	var elements = document.getElementsByClassName(classe);
	for (var i = 0; i < elements.length; i++) {
		elements[i].addEventListener('selectstart', (e) => { e.preventDefault(); });
	}
}

function registraAlertSelecao(){
	registraAlertSelecaoClasse("alert-text-selection")
}

function registraBlockSelecao(){
	registraBlockSelecaoClasse("block-text-selection")
}

function registraBlockCopyClasse(classe){
	jQuery("document").ready(function($){
	    $('.'+classe).bind('copy', function(e) {
	        e.preventDefault();
	    });
	});
}

function registraBlockSelectAll(){
	$(function(){   
	    $(document).keydown(function(objEvent) {        
	        if (objEvent.ctrlKey) {          
	            if (objEvent.keyCode == 65) {                         
	            	alertSelecao();
	                return false;
	            }            
	        }        
	    });
	});
}