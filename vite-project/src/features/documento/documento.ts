import axios, { type AxiosPromise } from "axios"
import type { DocumentoRequest } from "@/features/documento/interfaces/documento.type";

const API_URL = "http://localhost:8000"

export const enviarDocumento = async (data: DocumentoRequest): AxiosPromise<void> => {
    const response = await axios.post(`${API_URL}/documento/`, data)
    return response.data
}




