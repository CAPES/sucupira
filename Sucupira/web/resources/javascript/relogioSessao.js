/**
 * Responsável por tratar as operação referentes ao relógio de sessão da aplicação
 */

function intdiv(op1, op2) {
	return (op1 / op2 - op1 % op2 / op2);
};


var atualizarTempo =  function mostrarInformacaofunction() {
	if((hora > 0) || (min > 0)){
    	if(min == 0){
    		min = 59;
    		hora = hora - 1
        } else {
        	min = min - 1;
		}

        if(hora.toString().length == 1){
        	hora = "0" + hora;
        }

        if(min.toString().length == 1){
        	min = "0" + min;
        }

        if (jQuery('#spanRelogio')) { 
        	if (hora == 0 && min == 0) {
        		jQuery('#spanRelogio').html('Sessão Expirada');
        		jQuery('#botaoRenovarSession').hide("slow");
        	}
        	else { 
        		jQuery('#spanRelogio').html(hora + ":" + min);
        	}
        }
	}
};

var hora, min;
function  relogioSession(tempo) {	
	
	if (jQuery('#tempoSessao')) {				
		jQuery('#tempoSessao').html ( '<b><em>Tempo Restante de Sessão:</b></em> <span id="spanRelogio" title="Tempo restante para a expiração da sessão."></span>');								
	}
	
	min = tempo;
	
	hora = intdiv(min, 60);
	
	min = min % 60;

	
	if (hora.toString().length == 1) { 
		hora = "0" + hora;
	}
	
	if (min.toString().length == 1) { 
		min = "0" + min;
	}
	
	if (jQuery('#spanRelogio')) { 
		jQuery('#spanRelogio').html(hora + ":" + min);				
	}
	
	setInterval(atualizarTempo, 60000);
	
};