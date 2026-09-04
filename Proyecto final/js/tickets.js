// tickets.js
document.addEventListener('DOMContentLoaded', function() {
    const ticketList = document.getElementById('ticket-list');
    const createTicketForm = document.getElementById('create-ticket-form');

    // Fetch and display tickets
    function fetchTickets() {
        // Simulated fetch request
        const tickets = [
            { id: 1, title: 'Issue with login', status: 'Open' },
            { id: 2, title: 'Bug in payment system', status: 'In Progress' },
            { id: 3, title: 'Feature request: Dark mode', status: 'Closed' }
        ];

        tickets.forEach(ticket => {
            const ticketItem = document.createElement('li');
            ticketItem.textContent = `${ticket.title} - Status: ${ticket.status}`;
            ticketList.appendChild(ticketItem);
        });
    }

    // Create a new ticket
    createTicketForm.addEventListener('submit', function(event) {
        event.preventDefault();
        const ticketTitle = document.getElementById('ticket-title').value;

        if (ticketTitle) {
            const newTicket = {
                id: Date.now(),
                title: ticketTitle,
                status: 'Open'
            };
            const ticketItem = document.createElement('li');
            ticketItem.textContent = `${newTicket.title} - Status: ${newTicket.status}`;
            ticketList.appendChild(ticketItem);
            createTicketForm.reset();
        }
    });

    fetchTickets();
});