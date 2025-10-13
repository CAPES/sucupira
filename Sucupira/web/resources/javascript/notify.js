
/*
 * Creates the message componente
 * @constructor 
 * @returns {undefined}
 */
var Messages = function Messages() {

    /*
     * Creates the container position
     * @param {type} x - the X position left|right|center
     * @param {type} y - the Y position top|bottom
     * @param {type} elem - Element type. eg.: 'div', 'span'
     * @returns {Node}
     */
    this.Container = function Container(x, y, elem) {
        this.x = (typeof x !== 'undefined') ? x : 'right';
        this.y = (typeof y !== 'undefined') ? y : 'top';
        this.element = (typeof elem === 'undefined') ? 'div' : elem;
        this.HTMLElement = createElement(this.element, this.x, this.y);

        function createElement(tag, posX, posY) {
            var element = document.createElement(tag);
            element.className = "messages-container " + posY + " " + posX;
            return document.body.appendChild(element);
        }
        return this.HTMLElement;
    };

    /*
     * Creates the Message element
     * @param {string} message - content of the message
     * @param {string} style - css classs 'message-success', 'message-info', 'message-warning', 'message-danger'
     * @param {object} options - Extra options
     * @returns {unresolved}
     */
    this.Message = function Message(message, style, options) {
        this.message = message;
        this.style = style;
        this.options = options;
        var defaultConfig = {
            posX: 'right', // left|center|right
            posY: 'top', // top|bottom
            closable: false,
            timeout: 1000,
            static: false,
            effect: false
        };
        defaultConfig.effect = (typeof this.options.effect === 'undefined') ? defaultConfig.effect : this.options.effect;
        defaultConfig.timeout = (typeof this.options.timeout === 'undefined') ? defaultConfig.timeout : this.options.timeout;
        defaultConfig.static = (typeof this.options.static === 'undefined') ? defaultConfig.static : this.options.static;
        defaultConfig.closable = (typeof this.options.closable === 'undefined') ? defaultConfig.closable : this.options.closable;
        if (defaultConfig.static) {
            defaultConfig.closable = true;
        }


        this.container = (getContainer(this.options.posX, this.options.posY)) ? getContainer(this.options.posX, this.options.posY) : createContainer(this.options.posX, this.options.posY);
        this.messageElement = createMessage(this.message, this.style);


        /*
         * Get the parent conteiner
         * @param {string} x - the X position of the notification
         * @param {string} y - the Y position of the notification
         * @returns {Element}
         */
        function getContainer(x, y) {
            var x = (x === 'left' || x === 'center' || x === 'right') ? '.' + x : console.error('posX incorreta. Fornecer \'left|center|right\'. Valor padrão Assumido');
            var y = (y === 'top' || y === 'bottom') ? '.' + y : console.error('posY incorreta. Fornecer \'top|bottom\'. Valor padrão Assumido');
            if (typeof x === 'undefined')
                x = '.' + defaultConfig.posX;
            if (typeof y === 'undefined')
                y = '.' + defaultConfig.posY;
            return document.querySelector('.messages-container' + x + y);
        }


        function createContainer(x, y) {
            if (typeof x === 'undefined')
                x = '.' + defaultConfig.posX;
            if (typeof y === 'undefined')
                y = '.' + defaultConfig.posY;
            var newContainer = new Messages();

            return new newContainer.Container(x, y);
        }

        function createMessage(message, style) {
            var element = document.createElement('div');
            element.className = 'message ' + style;
            element.innerHTML = message;

            if (defaultConfig.closable) {
                var closeBtn = document.createElement('a');
                closeBtn.className = "message-close";
                closeBtn.innerHTML = "X";

                closeBtn.addEventListener('click', function (e) {
                    defaultConfig.timeout = 0;
                    removeElement(element, element.parentElement);
                });

                element.appendChild(closeBtn);
            }


            return element;
        }

        function positionElement(element, parent) {

            if (parent.className.indexOf('top') >= 0) {
                parent.appendChild(element);
            } else {
                parent.insertBefore(element, parent.firstChild);
            }
            if (!defaultConfig.static) {
                removeElement(element, parent);
            }
            return element;
        }
        function removeElement(element, parent) {
            return setTimeout(function () {
                if (defaultConfig.effect) {

                    var thisOpacity = 1;
                    element.style.opacity = thisOpacity;
                    var opacity = setInterval(function () {
                        thisOpacity = thisOpacity - 0.1;
                        element.style.opacity = thisOpacity;

                        if (thisOpacity <= 0) {
                            clearInterval(opacity);
                            parent.removeChild(element);

                            if (parent.children.length === 0) {
                                parent.parentNode.removeChild(parent);
                            }
                        }
                    }, 10);


                } else {
                    parent.removeChild(element);
                }

                if (parent.children.length === 0) {
                    parent.parentNode.removeChild(parent);
                }
            }, defaultConfig.timeout);
        }
        return positionElement(this.messageElement, this.container);

    };

    var messageQueue = [];
};
var messages = new Messages();


