import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { DollarSign, CheckCircle2, AlertCircle } from "lucide-react";

const metrics = [
  {
    title: "Total a Pagar",
    value: "R$ 12.450,00",
    description: "5 boletos pendentes",
    icon: DollarSign,
    iconColor: "text-primary",
    iconBg: "bg-primary/10",
  },
  {
    title: "Boletos Pagos (Mês)",
    value: "R$ 8.320,00",
    description: "12 boletos pagos",
    icon: CheckCircle2,
    iconColor: "text-success",
    iconBg: "bg-success/10",
  },
  {
    title: "Vencidos",
    value: "R$ 1.890,00",
    description: "2 boletos vencidos",
    icon: AlertCircle,
    iconColor: "text-destructive",
    iconBg: "bg-destructive/10",
  },
];

export function MetricCards() {
  return (
    <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
      {metrics.map((metric) => (
        <Card key={metric.title} className="border-border/50 shadow-sm">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium text-muted-foreground">
              {metric.title}
            </CardTitle>
            <div className={`p-2 rounded-lg ${metric.iconBg}`}>
              <metric.icon className={`h-4 w-4 ${metric.iconColor}`} />
            </div>
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-card-foreground">
              {metric.value}
            </div>
            <p className="text-xs text-muted-foreground mt-1">
              {metric.description}
            </p>
          </CardContent>
        </Card>
      ))}
    </div>
  );
}
