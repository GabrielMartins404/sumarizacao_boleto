import { Header } from "@/components/dashboard/header";
import { MetricCards } from "@/components/dashboard/metric-cards";
import { BoletosTable } from "@/components/dashboard/boletos-table";

export default function DashboardPage() {
  return (
    <div className="px-4 py-6 sm:px-6 lg:px-8 pt-16 lg:pt-6">
      <div className="mx-auto max-w-7xl space-y-6">
        <Header />
        <MetricCards />
        <BoletosTable />
      </div>
    </div>
  );
}
