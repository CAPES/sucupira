jQuery(document).ready(function (e) {
    jQuery('[ui-popup]').on('click', function (event) {
        event.preventDefault()
        jQuery('.group-bg-overlay').fadeIn(100);
        var targetElm = jQuery(this).attr('target');
        jQuery(targetElm).fadeIn(250);
        jQuery('.group-views').fadeIn(250);

        jQuery(document).on('keydown', function(e){
            if(e.keyCode == 27) {
                jQuery('.group-views .close').click();
            }
        })

    });
    jQuery('.group-bg-overlay').on('click', function (event) {
        jQuery('.group-views .close').click();

    });
    jQuery('.group-views .close').on('click', function (event) {
        jQuery('.group-bg-overlay').fadeOut(100);
        jQuery('.group-views').fadeOut(250);
        jQuery('.group-views').children('.content-info').each(function () {
            jQuery(this).fadeOut(100);
        });

    });
    jQuery('[toogle-search]').on('click', function (e) {
        jQuery('.info').slideUp(300, function () {
            jQuery('.pesquisa.unchecked').slideDown(100);
        })
    })
    //new messages.Message('<h3>Manutenção</h3><p>Manutenção o prevista para 23/12/2016 20:00 até 24/12/2016 11:00</p>', 'message-danger', { posX: 'center', posY: 'top', static: true, effect: true });
    $('.form-control.cpf').mask('000.000.000-00');
    $('.form-control.issn').mask('####-###A', {'translation': { A:{pattern: /[X0-9]/}}});
    $('.form-control.isbn').mask('000000000A000', {'translation': { A:{pattern: /[x0-9]/}}});
    $('.form-control.outro').mask('#############');
    $('.form-control.data').mask('##/##/####');
    $('.form-control.telefone').mask("(99) 9999-99990");
    $('.form-control.latitude').mask("N999.999999", {'translation': { N:{pattern: /[-]/, optional: true}}});
    $('.form-control.longitude').mask("N999.999999", {'translation': { N:{pattern: /[-]/, optional: true}}});
    $('.form-control.cep').mask("99999-999");
});


function montarTabelaOrdenacao(){
	jQuery.each(jQuery("table.tablesorter"), function(j,table){
		headers = {};
		
		jQuery("thead th",table).each(function(j,linha) { 
            if(jQuery(linha).hasClass("noSorter")){
            	headers[j] = {
            		    sorter:false
            	};
            }
        });
		jQuery(table).tablesorter({
			widgets: ['zebra'],
			dateFormat: "pt",
			headers:headers
		});
	});
	
};

function selecionarOrdenacao(link){
	
	coluna = jQuery('.headerSortUp').index();
	orderby = 1;
	
	if(coluna == -1){
		coluna = jQuery('.headerSortDown').index();
		orderby = 0;
	}

	if(coluna != -1){
		var form = jQuery(link).parents('form:first');
		jQuery('<input>').attr({
		    type: 'hidden',
		    id: 'orderby',
		    name: 'orderby',
			value:coluna
		}).appendTo(form);

		jQuery('<input>').attr({
		    type: 'hidden',
		    id: 'colunasort',
		    name: 'colunasort',
			value:orderby
		}).appendTo(form);
	}	
};

function check(id){
	var campo = document.getElementById(id);
	if(campo != null)
		campo.checked = true;
	else{
		var n = id.lastIndexOf(":");
		var idSearch = id;	  
		if(n > 0){
			idSearch = id.substring(n,id.length);
		}
		
		$( "input[id$='"+idSearch+"']" ).prop( "checked", true );
	}	  
};

function notcheck(id){
	document.getElementById(id).checked = false;
};

function checkOnlyOne(check, checkOnlyOne){
	var checkValue = false;
	
	if(jQuery(check).is(':checked')){
		checkValue = true;
	}
	
	jQuery("."+checkOnlyOne).attr('checked', false);

	check.checked = checkValue;
	
};

function checkAll(check, classe){	
	var checkValue = false;	
	if(jQuery(check).is(':checked')){
		checkValue = true;
	}	
	jQuery("."+classe).attr('checked', checkValue);	
};

function checkTodosMenosClasseEspecifica(check, classe){	
	var checkValue = false;	
	if(jQuery(check).is(':checked')){
		checkValue = true;
	}
	
	jQuery('input[type=checkbox]').each(function () {
        if (this.className != classe) {
        	this.checked = checkValue; 
        }
	});
};

$(function () {
	$('[data-toggle="tooltip"]').tooltip()
});

function configurarTooltip(classe, conteudo) {
//	console.log(conteudo);
//	console.log(jQuery('.' + classe));
//	jQuery('.' + classe).tooltip({ content: function() { return '<div>' + conteudo + '</div>'; }});
//	console.log(jQuery('.' + classe).tooltip({content: conteudo}));
	
	$('.' + classe).each(function() {
        $(this).tooltip({ content: function() { return '<div style=\"font-size: 12px;\">' + conteudo + '</div>'; }});
    });
}