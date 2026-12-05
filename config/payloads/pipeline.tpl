module com.mokapotlabs.invoiceassistant.payloads
app "Invoice Payload Boundaries" via rest

connector invoice-documents = filesystem.objects@1

publish invoice-document-store = object.filesystem (
  binding = invoice-documents,
  root = invoice-documents
)
source invoice-document-store = object.filesystem (
  binding = invoice-documents,
  root = invoice-documents
)

record UploadedInvoice
  invoice: payload_ref

payload invoice-file = upload invoice-document-store (
  field = UploadedInvoice.invoice,
  contentTypes = ["application/pdf"],
  maxBytes = 2900000,
  scope = invoice.write
)
payload invoice-file-download = download invoice-document-store (
  field = UploadedInvoice.invoice,
  contentTypes = ["application/pdf"],
  scope = invoice.read
)
