"use client";

import React from "react"

import { useState, useRef } from "react";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@/components/ui/sheet";
import { cn } from "@/lib/utils";
import {
  Eye,
  Paperclip,
  CheckCircle2,
  Clock,
  AlertCircle,
  Calendar,
  Building2,
  Receipt,
  CreditCard,
} from "lucide-react";

type BoletoStatus = "pendente" | "vencido" | "pago";

interface Boleto {
  id: string;
  beneficiario: string;
  valor: number;
  vencimento: string;
  status: BoletoStatus;
  linhaDigitavel?: string;
  dataPagamento?: string;
  comprovanteUrl?: string;
}

const boletos: Boleto[] = [
  {
    id: "1",
    beneficiario: "CPFL Energia",
    valor: 245.8,
    vencimento: "2026-01-28",
    status: "pendente",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000024580",
  },
  {
    id: "2",
    beneficiario: "Sabesp - Saneamento",
    valor: 89.5,
    vencimento: "2026-01-15",
    status: "vencido",
    linhaDigitavel: "84630000000 89500000000 00000000000 7 84340000008950",
  },
  {
    id: "3",
    beneficiario: "Claro Internet",
    valor: 149.9,
    vencimento: "2026-01-20",
    status: "pago",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000014990",
    dataPagamento: "2026-01-18",
    comprovanteUrl: "/comprovante-claro.pdf",
  },
  {
    id: "4",
    beneficiario: "Condomínio Ed. Solar",
    valor: 580.0,
    vencimento: "2026-01-30",
    status: "pendente",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000058000",
  },
  {
    id: "5",
    beneficiario: "Seguro Auto Porto",
    valor: 320.0,
    vencimento: "2026-01-10",
    status: "pago",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000032000",
    dataPagamento: "2026-01-08",
    comprovanteUrl: "/comprovante-porto.pdf",
  },
  {
    id: "6",
    beneficiario: "NET Telecomunicações",
    valor: 199.9,
    vencimento: "2026-02-05",
    status: "pendente",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000019990",
  },
  {
    id: "7",
    beneficiario: "Aluguel - Imobiliária XYZ",
    valor: 1850.0,
    vencimento: "2026-01-05",
    status: "pago",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000185000",
    dataPagamento: "2026-01-04",
    comprovanteUrl: "/comprovante-aluguel.pdf",
  },
  {
    id: "8",
    beneficiario: "Escola Infantil Arco-Íris",
    valor: 950.0,
    vencimento: "2026-01-12",
    status: "vencido",
    linhaDigitavel: "23793.38128 60000.000003 00000.000402 1 84340000095000",
  },
];

const statusConfig: Record<
  BoletoStatus,
  { label: string; className: string; icon: typeof CheckCircle2 }
> = {
  pendente: {
    label: "Pendente",
    className:
      "bg-warning/15 text-warning-foreground border-warning/30 hover:bg-warning/20",
    icon: Clock,
  },
  vencido: {
    label: "Vencido",
    className:
      "bg-destructive/15 text-destructive border-destructive/30 hover:bg-destructive/20",
    icon: AlertCircle,
  },
  pago: {
    label: "Pago",
    className:
      "bg-success/15 text-success border-success/30 hover:bg-success/20",
    icon: CheckCircle2,
  },
};

type TabFilter = "todos" | "a-vencer" | "pagos";

function formatCurrency(value: number): string {
  return new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL",
  }).format(value);
}

function formatDate(dateString: string): string {
  const date = new Date(dateString);
  return date.toLocaleDateString("pt-BR");
}

export function BoletosManagement() {
  const [activeTab, setActiveTab] = useState<TabFilter>("todos");
  const [selectedBoleto, setSelectedBoleto] = useState<Boleto | null>(null);
  const [isSheetOpen, setIsSheetOpen] = useState(false);
  const [uploadingId, setUploadingId] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const filteredBoletos = boletos.filter((boleto) => {
    if (activeTab === "todos") return true;
    if (activeTab === "a-vencer")
      return boleto.status === "pendente" || boleto.status === "vencido";
    if (activeTab === "pagos") return boleto.status === "pago";
    return true;
  });

  const handleViewReceipt = (boleto: Boleto) => {
    setSelectedBoleto(boleto);
    setIsSheetOpen(true);
  };

  const handleAttachClick = (boletoId: string) => {
    setUploadingId(boletoId);
    fileInputRef.current?.click();
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file && uploadingId) {
      // Simulated upload - in real app would upload to server
      console.log(`Uploading ${file.name} for boleto ${uploadingId}`);
      setUploadingId(null);
    }
    e.target.value = "";
  };

  const counts = {
    todos: boletos.length,
    aVencer: boletos.filter(
      (b) => b.status === "pendente" || b.status === "vencido"
    ).length,
    pagos: boletos.filter((b) => b.status === "pago").length,
  };

  return (
    <div className="space-y-6">
      {/* Hidden file input for attachment */}
      <input
        ref={fileInputRef}
        type="file"
        accept=".pdf,.png,.jpg,.jpeg"
        className="hidden"
        onChange={handleFileChange}
      />

      {/* Tabs */}
      <Tabs
        value={activeTab}
        onValueChange={(v) => setActiveTab(v as TabFilter)}
      >
        <TabsList className="bg-card border border-border/50 p-1">
          <TabsTrigger
            value="todos"
            className="data-[state=active]:bg-primary data-[state=active]:text-primary-foreground"
          >
            Todos
            <Badge
              variant="secondary"
              className="ml-2 bg-muted text-muted-foreground"
            >
              {counts.todos}
            </Badge>
          </TabsTrigger>
          <TabsTrigger
            value="a-vencer"
            className="data-[state=active]:bg-primary data-[state=active]:text-primary-foreground"
          >
            A Vencer
            <Badge
              variant="secondary"
              className="ml-2 bg-muted text-muted-foreground"
            >
              {counts.aVencer}
            </Badge>
          </TabsTrigger>
          <TabsTrigger
            value="pagos"
            className="data-[state=active]:bg-primary data-[state=active]:text-primary-foreground"
          >
            Pagos
            <Badge
              variant="secondary"
              className="ml-2 bg-muted text-muted-foreground"
            >
              {counts.pagos}
            </Badge>
          </TabsTrigger>
        </TabsList>
      </Tabs>

      {/* Table */}
      <div className="bg-card rounded-xl border border-border/50 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow className="border-border/50 bg-muted/30 hover:bg-muted/30">
                <TableHead className="text-muted-foreground font-semibold">
                  Beneficiário
                </TableHead>
                <TableHead className="text-muted-foreground font-semibold">
                  Valor
                </TableHead>
                <TableHead className="text-muted-foreground font-semibold">
                  Vencimento
                </TableHead>
                <TableHead className="text-muted-foreground font-semibold">
                  Status
                </TableHead>
                <TableHead className="text-muted-foreground font-semibold text-right">
                  Ações
                </TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {filteredBoletos.map((boleto) => {
                const StatusIcon = statusConfig[boleto.status].icon;
                return (
                  <TableRow
                    key={boleto.id}
                    className="border-border/50 hover:bg-accent/50 transition-colors"
                  >
                    <TableCell>
                      <div className="flex items-center gap-3">
                        <div className="h-9 w-9 rounded-lg bg-primary/10 flex items-center justify-center shrink-0">
                          <Building2 className="h-4 w-4 text-primary" />
                        </div>
                        <span className="font-medium text-card-foreground">
                          {boleto.beneficiario}
                        </span>
                      </div>
                    </TableCell>
                    <TableCell className="font-semibold text-card-foreground">
                      {formatCurrency(boleto.valor)}
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <div className="flex items-center gap-2">
                        <Calendar className="h-4 w-4" />
                        {formatDate(boleto.vencimento)}
                      </div>
                    </TableCell>
                    <TableCell>
                      <Badge
                        variant="outline"
                        className={cn(
                          "font-medium gap-1.5",
                          statusConfig[boleto.status].className
                        )}
                      >
                        <StatusIcon className="h-3 w-3" />
                        {statusConfig[boleto.status].label}
                      </Badge>
                    </TableCell>
                    <TableCell className="text-right">
                      {boleto.status === "pago" ? (
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => handleViewReceipt(boleto)}
                          className="text-primary hover:text-primary hover:bg-primary/10"
                        >
                          <Eye className="h-4 w-4 mr-1.5" />
                          Ver Comprovante
                        </Button>
                      ) : (
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => handleAttachClick(boleto.id)}
                          className="text-muted-foreground hover:text-foreground hover:bg-accent"
                        >
                          <Paperclip className="h-4 w-4 mr-1.5" />
                          Anexar
                        </Button>
                      )}
                    </TableCell>
                  </TableRow>
                );
              })}
            </TableBody>
          </Table>
        </div>

        {filteredBoletos.length === 0 && (
          <div className="flex flex-col items-center justify-center py-12 text-center">
            <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center mb-4">
              <Receipt className="h-6 w-6 text-muted-foreground" />
            </div>
            <p className="text-muted-foreground">
              Nenhum boleto encontrado nesta categoria.
            </p>
          </div>
        )}
      </div>

      {/* Receipt Sheet */}
      <Sheet open={isSheetOpen} onOpenChange={setIsSheetOpen}>
        <SheetContent className="sm:max-w-md">
          <SheetHeader>
            <SheetTitle className="flex items-center gap-2">
              <Receipt className="h-5 w-5 text-primary" />
              Comprovante de Pagamento
            </SheetTitle>
            <SheetDescription>
              Detalhes do pagamento e comprovante anexado
            </SheetDescription>
          </SheetHeader>

          {selectedBoleto && (
            <div className="mt-6 space-y-6">
              {/* Receipt Image Placeholder */}
              <div className="relative aspect-[3/4] w-full rounded-xl border-2 border-dashed border-border bg-muted/50 overflow-hidden">
                <div className="absolute inset-0 flex flex-col items-center justify-center text-center p-4">
                  <div className="h-16 w-16 rounded-full bg-success/10 flex items-center justify-center mb-4">
                    <CheckCircle2 className="h-8 w-8 text-success" />
                  </div>
                  <p className="font-medium text-card-foreground">
                    Comprovante Anexado
                  </p>
                  <p className="text-sm text-muted-foreground mt-1">
                    comprovante-{selectedBoleto.id}.pdf
                  </p>
                </div>
              </div>

              {/* Payment Details */}
              <div className="space-y-4">
                <h4 className="font-semibold text-card-foreground flex items-center gap-2">
                  <CreditCard className="h-4 w-4 text-primary" />
                  Detalhes do Pagamento
                </h4>

                <div className="space-y-3">
                  <div className="flex justify-between items-start py-2 border-b border-border/50">
                    <span className="text-sm text-muted-foreground">
                      Beneficiário
                    </span>
                    <span className="text-sm font-medium text-card-foreground text-right">
                      {selectedBoleto.beneficiario}
                    </span>
                  </div>

                  <div className="flex justify-between items-center py-2 border-b border-border/50">
                    <span className="text-sm text-muted-foreground">Valor</span>
                    <span className="text-sm font-semibold text-success">
                      {formatCurrency(selectedBoleto.valor)}
                    </span>
                  </div>

                  <div className="flex justify-between items-center py-2 border-b border-border/50">
                    <span className="text-sm text-muted-foreground">
                      Vencimento
                    </span>
                    <span className="text-sm font-medium text-card-foreground">
                      {formatDate(selectedBoleto.vencimento)}
                    </span>
                  </div>

                  {selectedBoleto.dataPagamento && (
                    <div className="flex justify-between items-center py-2 border-b border-border/50">
                      <span className="text-sm text-muted-foreground">
                        Data do Pagamento
                      </span>
                      <span className="text-sm font-medium text-card-foreground">
                        {formatDate(selectedBoleto.dataPagamento)}
                      </span>
                    </div>
                  )}

                  <div className="flex justify-between items-center py-2">
                    <span className="text-sm text-muted-foreground">
                      Status
                    </span>
                    <Badge
                      variant="outline"
                      className={cn(
                        "font-medium gap-1",
                        statusConfig[selectedBoleto.status].className
                      )}
                    >
                      <CheckCircle2 className="h-3 w-3" />
                      {statusConfig[selectedBoleto.status].label}
                    </Badge>
                  </div>
                </div>
              </div>

              {/* Linha Digitável */}
              {selectedBoleto.linhaDigitavel && (
                <div className="space-y-2">
                  <h4 className="font-semibold text-card-foreground text-sm">
                    Linha Digitável
                  </h4>
                  <div className="bg-muted/50 rounded-lg p-3 border border-border/50">
                    <code className="text-xs text-muted-foreground font-mono break-all">
                      {selectedBoleto.linhaDigitavel}
                    </code>
                  </div>
                </div>
              )}

              {/* Actions */}
              <div className="flex gap-3 pt-2">
                <Button variant="outline" className="flex-1 bg-transparent">
                  Baixar PDF
                </Button>
                <Button className="flex-1 bg-primary hover:bg-primary/90">
                  Compartilhar
                </Button>
              </div>
            </div>
          )}
        </SheetContent>
      </Sheet>
    </div>
  );
}
