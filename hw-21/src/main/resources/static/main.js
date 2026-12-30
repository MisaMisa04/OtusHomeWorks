$(() => {
    $('table>tbody').empty()
    $('.btn-client-create').click(createClient)
    $('.btn-client-list').click(listClients)
})

const createClient = () => {
    const clientName = prompt('Type client name pls:')
    if (clientName == null)
        return;
    $.ajax({
        type: "POST",
        url: "/api/v1/client",
        data: { name: clientName }
    }).done((raw) => {
        const resp = JSON.parse(raw)
        alert(`Created new client ${resp.name} with ID=${resp.id}`)
        tbodyAddRow($('.clients-list>tbody'), resp.id, resp.name)
    })
}

const listClients = () => {
    $.ajax({
        type: "GET",
        url: "/api/v1/client"
    }).done((raw) => {
        console.log(raw)
        const resp = JSON.parse(raw);
        const tbody = $('.clients-list>tbody')
        tbody.empty()
        console.log(resp)
        resp.forEach(element => {
            console.log(element)
            tbodyAddRow(tbody, element.id, element.name)
        });
    })
}

/*const tbodyAddRow = (tbody, id, name) => {
    if ($(tbody).is(":empty"))
        tbody.html(`
                <tr>
                    <td class="clients-list-id">${id}</td>
                    <td>${name}</td>
                </tr>`)
    else
        $(tbody).find('tr:last').after(`
                <tr>
                    <td class="clients-list-id">${id}</td>
                    <td>${name}</td>
                </tr>`)
}*/

const tbodyAddRow = (tbody, id, name) => {
    const $tr = $('<tr>');
    $('<td>').addClass('clients-list-id').text(id).appendTo($tr);
    $('<td>').text(name).appendTo($tr);
    

    if ($(tbody).is(':empty'))
        tbody.html($tr);
    else
        $(tbody).find('tr:last').after($tr);
}