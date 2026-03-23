import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { cn } from "@/lib/utils";

type BoletoStatus = "pendente" | "processando" | "pago";

interface Boleto {
  id: string;
  cedente: string;
  valor: string;
  vencimento: string;
  status: BoletoStatus;
}

const boletos: Boleto[] = [
  {
    id: "1",
    cedente: "CPFL Energia",
    valor: "R$ 245,80",
    vencimento: "28/01/2026",
    status: "pendente",
  },
  {
    id: "2",
    cedente: "Sabesp",
    valor: "R$ 89,50",
    vencimento: "25/01/2026",
    status: "processando",
  },
  {
    id: "3",
    cedente: "Claro Internet",
    valor: "R$ 149,90",
    vencimento: "20/01/2026",
    status: "pago",
  },
  {
    id: "4",
    cedente: "Condomínio Ed. Solar",
    valor: "R$ 580,00",
    vencimento: "30/01/2026",
    status: "pendente",
  },
  {
    id: "5",
    cedente: "Seguro Auto Porto",
    valor: "R$ 320,00",
    vencimento: "15/01/2026",
    status: "pago",
  },
];

const statusConfig: Record<
  BoletoStatus,
  { label: string; className: string }
> = {
  pendente: {
    label: "Pendente",
    className: "bg-warning/15 text-warning-foreground border-warning/30 hover:bg-warning/20",
  },
  processando: {
    label: "Processando IA",
    className: "bg-primary/15 text-primary border-primary/30 hover:bg-primary/20",
  },
  pago: {
    label: "Pago",
    className: "bg-success/15 text-success border-success/30 hover:bg-success/20",
  },
};

export function BoletosTable() {
  return (
    <Card className="border-border/50 shadow-sm">
      <CardHeader className="pb-3">
        <CardTitle className="text-lg font-semibold text-card-foreground">
          Últimos Boletos Adicionados
        </CardTitle>
      </CardHeader>
      <CardContent className="p-0">
        <div className="overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow className="border-border/50 hover:bg-transparent">
                <TableHead className="text-muted-foreground font-medium">
                  Cedente
                </TableHead>
                <TableHead className="text-muted-foreground font-medium">
                  Valor
                </TableHead>
                <TableHead className="text-muted-foreground font-medium">
                  Vencimento
                </TableHead>
                <TableHead className="text-muted-foreground font-medium text-right">
                  Status
                </TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {boletos.map((boleto) => (
                <TableRow
                  key={boleto.id}
                  className="border-border/50 hover:bg-accent/50 cursor-pointer transition-colors"
                >
                  <TableCell className="font-medium text-card-foreground">
                    {boleto.cedente}
                  </TableCell>
                  <TableCell className="text-card-foreground">
                    {boleto.valor}
                  </TableCell>
                  <TableCell className="text-muted-foreground">
                    {boleto.vencimento}
                  </TableCell>
                  <TableCell className="text-right">
                    <Badge
                      variant="outline"
                      className={cn(
                        "font-medium",
                        statusConfig[boleto.status].className
                      )}
                    >
                      {statusConfig[boleto.status].label}
                    </Badge>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </div>
      </CardContent>
    </Card>
  );
}
